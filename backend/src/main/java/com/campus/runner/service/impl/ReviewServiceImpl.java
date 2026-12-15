package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.ResultCode;
import com.campus.runner.dto.ReviewCreateRequest;
import com.campus.runner.entity.OrderTask;
import com.campus.runner.entity.Review;
import com.campus.runner.entity.SysUser;
import com.campus.runner.enums.OrderStatus;
import com.campus.runner.mapper.OrderTaskMapper;
import com.campus.runner.mapper.ReviewMapper;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.service.CreditScoreService;
import com.campus.runner.service.OrderTrackService;
import com.campus.runner.service.ReviewService;
import com.campus.runner.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单评价业务实现。
 *
 * <p>评价创建在一个事务中完成：锁定订单行 → 校验参与者与状态 → 防重复评价 → 写评价 →
 * 调整被评人信用分 → 双方均评价后把订单置为 REVIEWED 并写入轨迹。
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final int STATUS_NORMAL = 1;
    private static final int MAX_CONTENT_LENGTH = 500;
    private static final int REVIEWS_FOR_BOTH_SIDES = 2;
    private static final String ROLE_TYPE_USER_TO_RUNNER = "USER_TO_RUNNER";
    private static final String ROLE_TYPE_RUNNER_TO_USER = "RUNNER_TO_USER";

    private final ReviewMapper reviewMapper;
    private final OrderTaskMapper orderTaskMapper;
    private final SysUserMapper sysUserMapper;
    private final CreditScoreService creditScoreService;
    private final OrderTrackService orderTrackService;

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReviewVO createReview(Long userId, ReviewCreateRequest request) {
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        if (request.getOrderId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "订单 ID 不能为空");
        }
        if (request.getScore() == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "评分不能为空");
        }
        if (request.getScore() < 1 || request.getScore() > 5) {
            throw new BizException(ResultCode.BAD_REQUEST, "评分必须在 1 到 5 之间");
        }
        String content = trimToNull(request.getContent());
        validateLength(content, MAX_CONTENT_LENGTH, "评价内容");

        requireActiveUser(userId);
        Long orderId = request.getOrderId();

        // 锁定订单行，串行化同一订单的双向评价，避免并发评价时订单状态漏更新
        OrderTask order = orderTaskMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }

        boolean publisher = userId.equals(order.getPublisherId());
        boolean runner = order.getRunnerId() != null && order.getRunnerId().equals(userId);
        if (!publisher && !runner) {
            throw new BizException(ResultCode.FORBIDDEN, "仅订单参与者可以评价");
        }
        if (order.getStatus() != OrderStatus.DONE) {
            throw new BizException(ResultCode.CONFLICT, "仅已完成待评价（DONE）状态的订单可以评价");
        }

        Long revieweeId;
        String roleType;
        if (publisher) {
            if (order.getRunnerId() == null) {
                throw new BizException(ResultCode.CONFLICT, "订单缺少接单跑腿员，无法评价");
            }
            revieweeId = order.getRunnerId();
            roleType = ROLE_TYPE_USER_TO_RUNNER;
        } else {
            revieweeId = order.getPublisherId();
            roleType = ROLE_TYPE_RUNNER_TO_USER;
        }

        if (reviewMapper.selectByOrderAndReviewer(orderId, userId) != null) {
            throw new BizException(ResultCode.CONFLICT, "您已评价过该订单，不能重复评价");
        }

        Review review = new Review();
        review.setOrderId(orderId);
        review.setReviewerId(userId);
        review.setRevieweeId(revieweeId);
        review.setScore(request.getScore());
        review.setContent(content);
        review.setRoleType(roleType);
        try {
            reviewMapper.insert(review);
        } catch (DuplicateKeyException exception) {
            // 唯一索引 uk_review_order_reviewer 兜底
            throw new BizException(ResultCode.CONFLICT, "您已评价过该订单，不能重复评价");
        }

        // 被评人信用分规则（score - 3）统一由 CreditScoreService 处理
        creditScoreService.applyReviewCredit(revieweeId, request.getScore());

        List<Review> orderReviews = reviewMapper.selectByOrderId(orderId);
        if (orderReviews.size() == REVIEWS_FOR_BOTH_SIDES) {
            OrderTask patch = new OrderTask();
            patch.setId(orderId);
            patch.setStatus(OrderStatus.REVIEWED);
            if (orderTaskMapper.updateById(patch) == 0) {
                throw new BizException(ResultCode.CONFLICT, "订单状态更新失败，请刷新后重试");
            }
            orderTrackService.recordTrack(orderId, OrderStatus.DONE, OrderStatus.REVIEWED, "双方评价完成");
        }

        Review saved = reviewMapper.selectById(review.getId());
        SysUser reviewer = sysUserMapper.selectById(userId);
        SysUser reviewee = sysUserMapper.selectById(revieweeId);
        return ReviewVO.from(saved,
                reviewer == null ? null : reviewer.getNickname(),
                reviewee == null ? null : reviewee.getNickname());
    }

    @Override
    public List<ReviewVO> listByOrder(Long orderId) {
        if (orderId == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "订单 ID 不能为空");
        }
        if (orderTaskMapper.selectById(orderId) == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        List<Review> reviews = reviewMapper.selectByOrderId(orderId);
        if (reviews.isEmpty()) {
            return List.of();
        }
        Map<Long, SysUser> userCache = new HashMap<>();
        return reviews.stream().map(review -> {
            SysUser reviewer = userCache.computeIfAbsent(review.getReviewerId(), id -> sysUserMapper.selectById(id));
            SysUser reviewee = userCache.computeIfAbsent(review.getRevieweeId(), id -> sysUserMapper.selectById(id));
            return ReviewVO.from(review,
                    reviewer == null ? null : reviewer.getNickname(),
                    reviewee == null ? null : reviewee.getNickname());
        }).toList();
    }

    private void requireActiveUser(Long userId) {
        SysUser user = userId == null ? null : sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (!Integer.valueOf(STATUS_NORMAL).equals(user.getStatus())) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private void validateLength(String value, int maxLength, String fieldName) {
        if (value != null && value.length() > maxLength) {
            throw new BizException(ResultCode.BAD_REQUEST, fieldName + "长度不能超过 " + maxLength + " 个字符");
        }
    }
}
