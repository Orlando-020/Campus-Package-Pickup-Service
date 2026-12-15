package com.campus.runner.service.impl;

import com.campus.runner.entity.OrderTask;
import com.campus.runner.enums.OrderStatus;
import com.campus.runner.mapper.OrderTaskMapper;
import com.campus.runner.service.CreditScoreService;
import com.campus.runner.service.OrderTimeoutService;
import com.campus.runner.service.OrderTrackService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 超时订单自动取消实现。
 *
 * <p>扫描条件：状态为 PENDING 或 ACCEPTED，且 {@code expect_time < now - graceMinutes}，
 * 等价于当前时间已经超过 {@code expect_time + X}。每次最多处理 200 单，剩余订单在下一次调度继续处理；
 * 每单通过行锁重新读取状态并再次判断，避免与抢单、开始配送等并发操作冲突。
 * 取消后以系统身份（operator_id 为空）写入一条自动取消轨迹。
 */
@Service
public class OrderTimeoutServiceImpl implements OrderTimeoutService {

    private static final int BATCH_SIZE = 200;

    private final OrderTaskMapper orderTaskMapper;
    private final OrderTrackService orderTrackService;
    private final CreditScoreService creditScoreService;
    private final long graceMinutes;

    public OrderTimeoutServiceImpl(OrderTaskMapper orderTaskMapper,
                                   OrderTrackService orderTrackService,
                                   CreditScoreService creditScoreService,
                                   @Value("${app.order.auto-cancel.grace-minutes:30}") long graceMinutes) {
        this.orderTaskMapper = orderTaskMapper;
        this.orderTrackService = orderTrackService;
        this.creditScoreService = creditScoreService;
        this.graceMinutes = graceMinutes;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public int cancelExpiredOrders() {
        long effectiveGraceMinutes = Math.max(0, graceMinutes);
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(effectiveGraceMinutes);
        List<Long> candidateIds = orderTaskMapper.selectTimeoutOrderIds(deadline, BATCH_SIZE);
        if (candidateIds.isEmpty()) {
            return 0;
        }

        int cancelled = 0;
        for (Long orderId : candidateIds) {
            // 锁住订单行后重新读取，避免扫描查询与当前状态之间发生抢单/配送等并发变化
            OrderTask order = orderTaskMapper.selectByIdForUpdate(orderId);
            if (order == null) {
                continue;
            }
            OrderStatus from = order.getStatus();
            if (!OrderStatus.canTransfer(from, OrderStatus.CANCELLED)) {
                continue;
            }
            if (order.getExpectTime() == null || !order.getExpectTime().isBefore(deadline)) {
                continue;
            }

            String description = from == OrderStatus.PENDING
                    ? "超过期望完成时间 " + effectiveGraceMinutes + " 分钟仍未接单，系统自动取消"
                    : "超过期望完成时间 " + effectiveGraceMinutes + " 分钟仍未开始配送，系统自动取消";
            OrderTask patch = new OrderTask();
            patch.setId(orderId);
            patch.setStatus(OrderStatus.CANCELLED);
            if (orderTaskMapper.updateById(patch) == 0) {
                continue;
            }
            orderTrackService.recordTrack(orderId, from, OrderStatus.CANCELLED, description);
            creditScoreService.applyTimeoutPenalty(order.getPublisherId(), order.getRunnerId(), from);
            cancelled++;
        }
        return cancelled;
    }
}
