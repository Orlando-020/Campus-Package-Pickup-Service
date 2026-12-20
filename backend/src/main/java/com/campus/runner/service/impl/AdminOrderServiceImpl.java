package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.ResultCode;
import com.campus.runner.dto.AdminOrderStatusRequest;
import com.campus.runner.entity.OrderTask;
import com.campus.runner.entity.SysUser;
import com.campus.runner.entity.TaskType;
import com.campus.runner.enums.OrderStatus;
import com.campus.runner.mapper.OrderTaskMapper;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.mapper.TaskTypeMapper;
import com.campus.runner.service.AdminOrderService;
import com.campus.runner.service.OrderService;
import com.campus.runner.service.OrderTrackService;
import com.campus.runner.vo.OrderDetailVO;
import com.campus.runner.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 管理员全平台订单总览业务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminOrderServiceImpl implements AdminOrderService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_PAGE_SIZE = 100;

    private final OrderTaskMapper orderTaskMapper;
    private final TaskTypeMapper taskTypeMapper;
    private final SysUserMapper sysUserMapper;
    private final OrderService orderService;
    private final OrderTrackService orderTrackService;

    @Override
    public PageResult<OrderListVO> listOrders(String status, String startTime, String endTime,
                                              int pageNum, int pageSize) {
        int offset = resolveOffset(pageNum, pageSize);
        String statusFilter = normalizeStatusFilter(status);
        LocalDateTime start = parseTime(startTime, false);
        LocalDateTime end = parseTime(endTime, true);
        if (start != null && end != null && start.isAfter(end)) {
            throw new BizException(ResultCode.BAD_REQUEST, "开始时间不能晚于结束时间");
        }

        long total = orderTaskMapper.countAdminOrders(statusFilter, start, end);
        List<OrderTask> orders = total == 0
                ? List.of()
                : orderTaskMapper.selectAdminOrders(statusFilter, start, end, offset, pageSize);
        return new PageResult<>(total, toOrderListVOs(orders), pageNum, pageSize);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderDetailVO updateOrderStatus(Long adminId, Long orderId, AdminOrderStatusRequest request) {
        if (orderId == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "订单 ID 不能为空");
        }
        if (request == null || !StringUtils.hasText(request.getStatus())) {
            throw new BizException(ResultCode.BAD_REQUEST, "订单状态不能为空");
        }
        OrderStatus target;
        try {
            target = OrderStatus.valueOf(request.getStatus().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BizException(ResultCode.BAD_REQUEST, "status 参数不合法");
        }

        OrderTask order = orderTaskMapper.selectByIdForUpdate(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        OrderStatus from = order.getStatus();
        if (from != target) {
            OrderTask patch = new OrderTask();
            patch.setId(orderId);
            patch.setStatus(target);
            patch.setVersion((order.getVersion() == null ? 0 : order.getVersion()) + 1);
            if (target == OrderStatus.DONE || target == OrderStatus.REVIEWED) {
                LocalDateTime now = LocalDateTime.now();
                if (order.getPublisherConfirmTime() == null) {
                    patch.setPublisherConfirmTime(now);
                }
                if (order.getRunnerConfirmTime() == null) {
                    patch.setRunnerConfirmTime(now);
                }
            }
            if (orderTaskMapper.updateById(patch) == 0) {
                throw new BizException(ResultCode.CONFLICT, "订单状态更新失败，请刷新后重试");
            }
            orderTrackService.recordAdminTrack(orderId, from, target,
                    "管理员调整订单状态：" + from.getDescription() + " → " + target.getDescription());
        }
        return orderService.detail(orderId, adminId, "ADMIN");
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

    /**
     * 解析时间筛选参数，兼容 yyyy-MM-dd HH:mm:ss、ISO-8601 和 yyyy-MM-dd 三种格式；
     * 只有日期时，start 取当天 00:00:00，end 取当天 23:59:59。
     */
    private LocalDateTime parseTime(String value, boolean endOfDay) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String text = value.trim();
        try {
            return LocalDateTime.parse(text, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException ignored) {
            // 尝试 ISO-8601
        }
        try {
            return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            // 尝试 yyyy-MM-dd
        }
        try {
            LocalDate date = LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
            return endOfDay ? date.atTime(23, 59, 59) : date.atStartOfDay();
        } catch (DateTimeParseException exception) {
            throw new BizException(ResultCode.BAD_REQUEST,
                    "时间格式应为 yyyy-MM-dd HH:mm:ss、ISO-8601 或 yyyy-MM-dd");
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

    /**
     * 填充订单摘要字段，并补充任务类型名称与用户昵称（列表内使用本地缓存减少重复查询）。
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
