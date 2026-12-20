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
 * <p>仅订单发布方可以对接单跑腿员进行评价；评价创建在一个事务中完成：
 * 锁定订单行 → 校验发布方与状态 → 防重复评价 → 写评价 → 调整被评跑腿员信誉分 →
 * 把订单置为 REVIEWED 并写入轨迹。跑腿员不能给发布方打分，发布方信誉分不因评价变化。
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final int STATUS_NORMAL = 1;
    private static final int MAX_CONTENT_LENGTH = 500;
    private static final String ROLE_TYPE_USER_TO_RUNNER = "USER_TO_RUNNER";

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

        // 锁定订单行，避免重复评价或与订单状态更新并发导致脏写
        OrderTask order = orderTaskMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }

        // 评价权限仅属于发布方；接单跑腿员和其他用户均不可评价发布方
        if (!userId.equals(order.getPublisherId())) {
            throw new BizException(ResultCode.FORBIDDEN, "仅发布方可以评价接单跑腿员");
        }
        if (order.getStatus() != OrderStatus.DONE) {
            throw new BizException(ResultCode.CONFLICT, "仅已完成待评价（DONE）状态的订单可以评价");
        }
        Long revieweeId = order.getRunnerId();
        if (revieweeId == null) {
            throw new BizException(ResultCode.CONFLICT, "订单缺少接单跑腿员，无法评价");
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
        review.setRoleType(ROLE_TYPE_USER_TO_RUNNER);
        review.setAnonymous(Boolean.TRUE.equals(request.getAnonymous()));
        try {
            reviewMapper.insert(review);
        } catch (DuplicateKeyException exception) {
            // 唯一索引 uk_review_order_reviewer 兜底
            throw new BizException(ResultCode.CONFLICT, "您已评价过该订单，不能重复评价");
        }

        // 仅被评价的跑腿员按 score - 3 调整信誉分，发布方信誉分不受评价影响
        creditScoreService.applyReviewCredit(revieweeId, request.getScore());

        // 当前仅发布方评价跑腿员，一条评价即完成本订单的评价闭环
        OrderTask patch = new OrderTask();
        patch.setId(orderId);
        patch.setStatus(OrderStatus.REVIEWED);
        if (orderTaskMapper.updateById(patch) == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单状态更新失败，请刷新后重试");
        }
        orderTrackService.recordTrack(orderId, OrderStatus.DONE, OrderStatus.REVIEWED, "发布方评价完成");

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
