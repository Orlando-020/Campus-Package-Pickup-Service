package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.ResultCode;
import com.campus.runner.dto.OrderCreateRequest;
import com.campus.runner.entity.OrderTask;
import com.campus.runner.entity.SysUser;
import com.campus.runner.entity.TaskType;
import com.campus.runner.enums.OrderStatus;
import com.campus.runner.mapper.OrderTaskMapper;
import com.campus.runner.mapper.OrderTrackMapper;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.mapper.TaskTypeMapper;
import com.campus.runner.service.CreditScoreService;
import com.campus.runner.service.OrderService;
import com.campus.runner.service.OrderTrackService;
import com.campus.runner.vo.OrderDetailVO;
import com.campus.runner.vo.OrderListVO;
import com.campus.runner.vo.OrderTrackVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单核心业务实现。
 *
 * <p>写操作均在事务中完成，并遵守以下约束：
 * <ul>
 *     <li>接单大厅对所有登录用户开放，但列表排除自己发布的订单；抢单、开始配送仅限已认证跑腿员，
 *         抢单还要求信誉分不低于 60；</li>
 *     <li>发布、取消只能由发布方操作；开始配送只能由当前接单跑腿员操作；发布方确认收货且跑腿员确认送达，
 *         双方都确认后订单才从 DELIVERING 进入 DONE；</li>
 *     <li>抢单使用 {@link OrderTaskMapper#updateForGrab(Long, Long, Integer)} 乐观锁；</li>
 *     <li>状态变更前通过 {@link OrderStatus#canTransfer(OrderStatus, OrderStatus)} 校验，
 *         变更后必须通过 {@link OrderTrackService#recordTrack(Long, OrderStatus, OrderStatus, String)} 写入轨迹。</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_RUNNER = "RUNNER";
    private static final String ROLE_ADMIN = "ADMIN";
    private static final int CERT_STATUS_APPROVED = 2;
    private static final int STATUS_NORMAL = 1;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_ADDRESS_LENGTH = 255;
    private static final int MAX_CONTACT_LENGTH = 50;
    private static final int MAX_REMARK_LENGTH = 500;
    private static final int MAX_CANCEL_REASON_LENGTH = 200;
    private static final int MAX_PHOTO_URL_LENGTH = 255;
    private static final BigDecimal MAX_REWARD = new BigDecimal("99999999.99");
    private static final DateTimeFormatter ORDER_NO_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final OrderTaskMapper orderTaskMapper;
    private final OrderTrackMapper orderTrackMapper;
    private final OrderTrackService orderTrackService;
    private final TaskTypeMapper taskTypeMapper;
    private final SysUserMapper sysUserMapper;
    private final CreditScoreService creditScoreService;

    @Override
    @Transactional
    public OrderDetailVO publish(Long userId, OrderCreateRequest request) {
        requirePublisher(userId);
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        if (request.getTaskTypeId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "任务类型不能为空");
        }
        TaskType taskType = taskTypeMapper.selectById(request.getTaskTypeId());
        if (taskType == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "任务类型不存在");
        }

        BigDecimal reward = request.getReward();
        if (reward == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "赏金不能为空");
        }
        if (reward.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(ResultCode.BAD_REQUEST, "赏金必须大于 0");
        }
        if (reward.compareTo(MAX_REWARD) > 0) {
            throw new BizException(ResultCode.BAD_REQUEST, "赏金超出允许范围");
        }
        if (reward.stripTrailingZeros().scale() > 2) {
            throw new BizException(ResultCode.BAD_REQUEST, "赏金最多保留两位小数");
        }

        String pickupAddr = requireText(request.getPickupAddr(), "取件地点不能为空");
        validateLength(pickupAddr, MAX_ADDRESS_LENGTH, "取件地点");
        String deliveryAddr = requireText(request.getDeliveryAddr(), "送达地点不能为空");
        validateLength(deliveryAddr, MAX_ADDRESS_LENGTH, "送达地点");
        if (request.getExpectTime() == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "期望完成时间不能为空");
        }
        if (!request.getExpectTime().isAfter(LocalDateTime.now())) {
            throw new BizException(ResultCode.BAD_REQUEST, "期望完成时间必须晚于当前时间");
        }
        String remark = trimToNull(request.getRemark());
        validateLength(remark, MAX_REMARK_LENGTH, "备注");
        String contact = requireText(request.getContact(), "联系方式不能为空");
        validateLength(contact, MAX_CONTACT_LENGTH, "联系方式");
        String waybillPhoto = normalizePhotoUrl(request.getWaybillPhoto(), "快递单照片");

        OrderTask order = new OrderTask();
        order.setOrderNo(generateOrderNo());
        order.setTaskTypeId(taskType.getId());
        order.setPublisherId(userId);
        order.setReward(reward);
        order.setPickupAddr(pickupAddr);
        order.setDeliveryAddr(deliveryAddr);
        order.setExpectTime(request.getExpectTime());
        order.setRemark(remark);
        order.setContact(contact);
        order.setWaybillPhoto(waybillPhoto);
        order.setStatus(OrderStatus.PENDING);
        order.setVersion(0);
        orderTaskMapper.insert(order);

        orderTrackService.recordTrack(order.getId(), null, OrderStatus.PENDING, "创建");
        return buildDetail(getRequiredOrder(order.getId()));
    }

    @Override
    public PageResult<OrderListVO> listMyPublished(Long userId, String status, int pageNum, int pageSize) {
        requireActiveUser(userId);
        int offset = resolveOffset(pageNum, pageSize);
        String statusFilter = normalizeStatusFilter(status);
        long total = orderTaskMapper.countByPublisher(userId, statusFilter);
        List<OrderTask> orders = total == 0
                ? List.of()
                : orderTaskMapper.selectByPublisher(userId, statusFilter, offset, pageSize);
        return new PageResult<>(total, toOrderListVOs(orders), pageNum, pageSize);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderDetailVO cancel(Long userId, Long orderId, String reason) {
        requirePublisher(userId);
        OrderTask order = orderTaskMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        if (!userId.equals(order.getPublisherId())) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己发布的订单");
        }
        OrderStatus from = order.getStatus();
        if (!OrderStatus.canTransfer(from, OrderStatus.CANCELLED)) {
            throw new BizException(ResultCode.CONFLICT, "当前订单状态不允许取消");
        }

        String normalizedReason = trimToNull(reason);
        validateLength(normalizedReason, MAX_CANCEL_REASON_LENGTH, "取消说明");
        String description;
        if (from == OrderStatus.ACCEPTED) {
            if (normalizedReason == null) {
                throw new BizException(ResultCode.BAD_REQUEST, "已接单的订单取消时必须填写取消说明");
            }
            description = "取消订单（已接单）：" + normalizedReason;
        } else {
            description = normalizedReason == null ? "取消订单" : "取消订单：" + normalizedReason;
        }

        updateStatus(orderId, OrderStatus.CANCELLED);
        creditScoreService.applyCancelPenalty(userId, from);
        orderTrackService.recordTrack(orderId, from, OrderStatus.CANCELLED, description);
        return buildDetail(getRequiredOrder(orderId));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderDetailVO confirm(Long userId, Long orderId) {
        requireActiveUser(userId);
        OrderTask order = orderTaskMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        boolean publisher = userId.equals(order.getPublisherId());
        boolean runner = order.getRunnerId() != null && userId.equals(order.getRunnerId());
        if (!publisher && !runner) {
            throw new BizException(ResultCode.FORBIDDEN, "只有订单发布方或接单跑腿员可以确认");
        }
        OrderStatus from = order.getStatus();
        if (!OrderStatus.canTransfer(from, OrderStatus.DONE)) {
            throw new BizException(ResultCode.CONFLICT, "当前订单状态不允许确认完成");
        }

        boolean publisherConfirmed = order.getPublisherConfirmTime() != null;
        boolean runnerConfirmed = order.getRunnerConfirmTime() != null;
        if (publisher && publisherConfirmed) {
            throw new BizException(ResultCode.CONFLICT, "您已确认收货，无需重复确认");
        }
        if (runner && runnerConfirmed) {
            throw new BizException(ResultCode.CONFLICT, "您已确认送达，请等待发布方确认收货");
        }

        OrderTask patch = new OrderTask();
        patch.setId(orderId);
        LocalDateTime now = LocalDateTime.now();
        if (publisher) {
            patch.setPublisherConfirmTime(now);
            publisherConfirmed = true;
            if (!runnerConfirmed) {
                // 发布方先于接单方确认收货时，系统默认配送已送达并补记接单方确认时间，
                // 订单直接进入 DONE；若跑腿员先确认送达，仍需等待发布方确认收货。
                patch.setRunnerConfirmTime(now);
                runnerConfirmed = true;
            }
        } else {
            patch.setRunnerConfirmTime(now);
            runnerConfirmed = true;
        }
        boolean bothConfirmed = publisherConfirmed && runnerConfirmed;
        if (bothConfirmed) {
            patch.setStatus(OrderStatus.DONE);
        }
        if (orderTaskMapper.updateById(patch) == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单状态更新失败，请刷新后重试");
        }
        if (bothConfirmed) {
            String description = publisher && order.getRunnerConfirmTime() == null
                    ? "发布方确认收货，默认送达完成"
                    : "双方确认完成";
            orderTrackService.recordTrack(orderId, from, OrderStatus.DONE, description);
        }
        return buildDetail(getRequiredOrder(orderId));
    }

    @Override
    public PageResult<OrderListVO> hall(Long userId, Long taskTypeId, String sortBy, String sortOrder,
                                        int pageNum, int pageSize) {
        // 任务大厅保留进行中的订单（PENDING/ACCEPTED/DELIVERING）；完成后退出大厅，仅 PENDING 可抢单
        requireActiveUser(userId);
        int offset = resolveOffset(pageNum, pageSize);
        String sortField = normalizeSortBy(sortBy);
        String sortDirection = normalizeSortOrder(sortOrder);
        long total = orderTaskMapper.countHall(taskTypeId, userId);
        List<OrderTask> orders = total == 0
                ? List.of()
                : orderTaskMapper.selectHall(taskTypeId, userId, sortField, sortDirection, offset, pageSize);
        return new PageResult<>(total, toOrderListVOs(orders), pageNum, pageSize);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderDetailVO grab(Long userId, Long orderId) {
        SysUser runner = requireCertifiedRunner(userId);
        if (!creditScoreService.canAcceptOrders(runner.getCreditScore())) {
            throw new BizException(ResultCode.FORBIDDEN, "信誉分低于 60，已暂停接单");
        }
        OrderTask order = getRequiredOrder(orderId);
        if (userId.equals(order.getPublisherId())) {
            throw new BizException(ResultCode.CONFLICT, "不能抢自己发布的订单");
        }

        // 乐观锁：只有订单仍为 PENDING 且 version 一致时才能抢单成功，影响行数为 0 表示已被抢
        int updated = orderTaskMapper.updateForGrab(orderId, userId, order.getVersion());
        if (updated == 0) {
            throw new BizException(ResultCode.CONFLICT, "手慢了已被抢");
        }
        orderTrackService.recordTrack(orderId, OrderStatus.PENDING, OrderStatus.ACCEPTED, "抢单成功");
        return buildDetail(getRequiredOrder(orderId));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderDetailVO deliver(Long userId, Long orderId, String deliveryPhoto) {
        requireCertifiedRunner(userId);
        OrderTask order = orderTaskMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        if (order.getRunnerId() == null || !order.getRunnerId().equals(userId)) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己接的订单");
        }
        OrderStatus from = order.getStatus();
        if (!OrderStatus.canTransfer(from, OrderStatus.DELIVERING)) {
            throw new BizException(ResultCode.CONFLICT, "当前订单状态不允许开始配送");
        }

        String normalizedDeliveryPhoto = normalizePhotoUrl(deliveryPhoto, "送达照片");
        OrderTask patch = new OrderTask();
        patch.setId(orderId);
        patch.setStatus(OrderStatus.DELIVERING);
        patch.setDeliveryPhoto(normalizedDeliveryPhoto);
        if (orderTaskMapper.updateById(patch) == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单状态更新失败，请刷新后重试");
        }
        orderTrackService.recordTrack(orderId, from, OrderStatus.DELIVERING, "开始配送");
        return buildDetail(getRequiredOrder(orderId));
    }

    @Override
    public PageResult<OrderListVO> listMyTaken(Long userId, String status, int pageNum, int pageSize) {
        requireCertifiedRunner(userId);
        int offset = resolveOffset(pageNum, pageSize);
        String statusFilter = normalizeStatusFilter(status);
        long total = orderTaskMapper.countByRunner(userId, statusFilter);
        List<OrderTask> orders = total == 0
                ? List.of()
                : orderTaskMapper.selectByRunner(userId, statusFilter, offset, pageSize);
        return new PageResult<>(total, toOrderListVOs(orders), pageNum, pageSize);
    }

    @Override
    public OrderDetailVO detail(Long orderId, Long currentUserId, String currentRole) {
        OrderTask order = getRequiredOrder(orderId);
        boolean admin = ROLE_ADMIN.equals(currentRole);
        boolean publisher = currentUserId != null && currentUserId.equals(order.getPublisherId());
        boolean runner = currentUserId != null && order.getRunnerId() != null && currentUserId.equals(order.getRunnerId());
        if (!admin && !publisher && !runner) {
            throw new BizException(ResultCode.FORBIDDEN, "无权查看该订单");
        }
        return buildDetail(order);
    }

    private OrderTask getRequiredOrder(Long orderId) {
        OrderTask order = orderId == null ? null : orderTaskMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private void updateStatus(Long orderId, OrderStatus status) {
        OrderTask patch = new OrderTask();
        patch.setId(orderId);
        patch.setStatus(status);
        if (orderTaskMapper.updateById(patch) == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单状态更新失败，请刷新后重试");
        }
    }

    private SysUser requireActiveUser(Long userId) {
        SysUser user = userId == null ? null : sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (!Integer.valueOf(STATUS_NORMAL).equals(user.getStatus())) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        return user;
    }

    /**
     * 发单方必须是状态正常的 USER 或 RUNNER。
     */
    private SysUser requirePublisher(Long userId) {
        SysUser user = requireActiveUser(userId);
        if (!ROLE_USER.equals(user.getRole()) && !ROLE_RUNNER.equals(user.getRole())) {
            throw new BizException(ResultCode.FORBIDDEN, "仅普通用户或跑腿员可以发布订单");
        }
        return user;
    }

    /**
     * 接单方必须是状态正常、role=RUNNER 且 cert_status=2 的已认证跑腿员。
     */
    private SysUser requireCertifiedRunner(Long userId) {
        SysUser user = requireActiveUser(userId);
        if (!ROLE_RUNNER.equals(user.getRole())) {
            throw new BizException(ResultCode.FORBIDDEN, "仅跑腿员可以执行该操作");
        }
        if (!Integer.valueOf(CERT_STATUS_APPROVED).equals(user.getCertStatus())) {
            throw new BizException(ResultCode.FORBIDDEN, "仅已通过认证的跑腿员可以接单");
        }
        return user;
    }

    private int resolveOffset(int pageNum, int pageSize) {
        if (pageNum < 1) {
            throw new BizException(ResultCode.BAD_REQUEST, "pageNum 必须大于等于 1");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new BizException(ResultCode.BAD_REQUEST, "pageSize 必须在 1 到 100 之间");
        }
        long offset = (long) (pageNum - 1) * pageSize;
        if (offset > Integer.MAX_VALUE) {
            throw new BizException(ResultCode.BAD_REQUEST, "分页偏移量过大");
        }
        return (int) offset;
    }

    private String normalizeStatusFilter(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status.trim().toUpperCase(Locale.ROOT)).name();
        } catch (IllegalArgumentException exception) {
            throw new BizException(ResultCode.BAD_REQUEST, "status 参数不合法");
        }
    }

    private String normalizeSortBy(String sortBy) {
        if (!StringUtils.hasText(sortBy)) {
            return "time";
        }
        String normalized = sortBy.trim().toLowerCase(Locale.ROOT);
        if (!"time".equals(normalized) && !"reward".equals(normalized)) {
            throw new BizException(ResultCode.BAD_REQUEST, "sortBy 仅支持 reward 或 time");
        }
        return normalized;
    }

    private String normalizeSortOrder(String sortOrder) {
        if (!StringUtils.hasText(sortOrder)) {
            return "desc";
        }
        String normalized = sortOrder.trim().toLowerCase(Locale.ROOT);
        if (!"asc".equals(normalized) && !"desc".equals(normalized)) {
            throw new BizException(ResultCode.BAD_REQUEST, "sortOrder 仅支持 asc 或 desc");
        }
        return normalized;
    }

    private String generateOrderNo() {
        int random = ThreadLocalRandom.current().nextInt(10000);
        return "CR" + LocalDateTime.now().format(ORDER_NO_TIME_FORMATTER) + String.format("%04d", random);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(ResultCode.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    /**
     * 照片地址由图片上传接口返回，可为空；这里只做去空白与长度保护。
     */
    private String normalizePhotoUrl(String value, String fieldName) {
        String normalized = trimToNull(value);
        validateLength(normalized, MAX_PHOTO_URL_LENGTH, fieldName);
        return normalized;
    }

    private void validateLength(String value, int maxLength, String fieldName) {
        if (value != null && value.length() > maxLength) {
            throw new BizException(ResultCode.BAD_REQUEST, fieldName + "长度不能超过 " + maxLength + " 个字符");
        }
    }

    private List<OrderListVO> toOrderListVOs(List<OrderTask> orders) {
        Map<Long, TaskType> taskTypeCache = new HashMap<>();
        Map<Long, SysUser> userCache = new HashMap<>();
        return orders.stream().map(order -> {
            OrderListVO vo = new OrderListVO();
            fillOrderListFields(vo, order, taskTypeCache, userCache);
            return vo;
        }).toList();
    }

    private OrderDetailVO buildDetail(OrderTask order) {
        OrderDetailVO detail = new OrderDetailVO();
        fillOrderListFields(detail, order, new HashMap<>(), new HashMap<>());
        detail.setRemark(order.getRemark());
        detail.setContact(order.getContact());
        detail.setWaybillPhoto(order.getWaybillPhoto());
        detail.setDeliveryPhoto(order.getDeliveryPhoto());
        detail.setPublisherConfirmTime(order.getPublisherConfirmTime());
        detail.setRunnerConfirmTime(order.getRunnerConfirmTime());
        detail.setTracks(orderTrackMapper.selectByOrderId(order.getId()).stream()
                .map(OrderTrackVO::from)
                .toList());
        return detail;
    }

    /**
     * 填充订单摘要字段，并通过本次请求内的本地缓存补充任务类型名称与用户昵称，避免列表查询的 N+1 问题。
     */
    private void fillOrderListFields(OrderListVO vo, OrderTask order,
                                     Map<Long, TaskType> taskTypeCache, Map<Long, SysUser> userCache) {
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTaskTypeId(order.getTaskTypeId());
        vo.setPublisherId(order.getPublisherId());
        vo.setRunnerId(order.getRunnerId());
        vo.setReward(order.getReward());
        vo.setPickupAddr(order.getPickupAddr());
        vo.setDeliveryAddr(order.getDeliveryAddr());
        vo.setExpectTime(order.getExpectTime());
        vo.setStatus(order.getStatus());
        vo.setVersion(order.getVersion());
        vo.setCreateTime(order.getCreateTime());
        vo.setUpdateTime(order.getUpdateTime());

        if (order.getTaskTypeId() != null) {
            TaskType taskType = taskTypeCache.computeIfAbsent(order.getTaskTypeId(), id -> taskTypeMapper.selectById(id));
            if (taskType != null) {
                vo.setTaskTypeName(taskType.getName());
            }
        }
        if (order.getPublisherId() != null) {
            SysUser publisher = userCache.computeIfAbsent(order.getPublisherId(), id -> sysUserMapper.selectById(id));
            if (publisher != null) {
                vo.setPublisherNickname(publisher.getNickname());
                vo.setPublisherCreditScore(publisher.getCreditScore());
            }
        }
        if (order.getRunnerId() != null) {
            SysUser runner = userCache.computeIfAbsent(order.getRunnerId(), id -> sysUserMapper.selectById(id));
            if (runner != null) {
                vo.setRunnerNickname(runner.getNickname());
            }
        }
    }
}
