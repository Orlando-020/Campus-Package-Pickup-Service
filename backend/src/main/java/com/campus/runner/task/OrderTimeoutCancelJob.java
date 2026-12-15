package com.campus.runner.task;

import com.campus.runner.service.OrderTimeoutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 超时订单自动取消调度入口。
 *
 * <p>默认每 60 秒执行一次，首次延迟 30 秒；扫描间隔、首次延迟和宽限时间 X 均可在
 * application.yml 的 {@code app.order.auto-cancel} 下调整。具体扫描与取消逻辑在
 * {@link OrderTimeoutService} 中完成，本类只负责调度、异常隔离和日志。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutCancelJob {

    private final OrderTimeoutService orderTimeoutService;

    @Scheduled(fixedDelayString = "${app.order.auto-cancel.fixed-delay-ms:60000}",
            initialDelayString = "${app.order.auto-cancel.initial-delay-ms:30000}")
    public void cancelTimeoutOrders() {
        try {
            int cancelled = orderTimeoutService.cancelExpiredOrders();
            if (cancelled > 0) {
                log.info("超时订单自动取消完成，本次取消 {} 单", cancelled);
            }
        } catch (Exception exception) {
            // 不让单次异常中断后续调度，下一轮会继续扫描
            log.error("超时订单自动取消任务执行失败", exception);
        }
    }
}
