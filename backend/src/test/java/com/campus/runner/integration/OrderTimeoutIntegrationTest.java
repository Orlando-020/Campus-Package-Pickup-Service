package com.campus.runner.integration;

import com.campus.runner.service.OrderTimeoutService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("超时订单自动取消集成测试")
class OrderTimeoutIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private OrderTimeoutService orderTimeoutService;

    @Value("${app.order.auto-cancel.grace-minutes:30}")
    private long graceMinutes;

    @Test
    @DisplayName("超过期望完成时间+X 的 PENDING、ACCEPTED 订单自动取消并写入系统轨迹")
    void expiredPendingAndAcceptedOrdersShouldBeAutoCancelledWithTracks() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");

        long pendingOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        long acceptedOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + acceptedOrderId + "/grab", runner.token(), null));

        LocalDateTime expiredTime = LocalDateTime.now().minusMinutes(graceMinutes + 5).withNano(0);
        setExpectTime(pendingOrderId, expiredTime);
        setExpectTime(acceptedOrderId, expiredTime);

        int cancelled = orderTimeoutService.cancelExpiredOrders();

        assertThat(cancelled).isEqualTo(2);
        assertThat(orderStatus(pendingOrderId)).isEqualTo("CANCELLED");
        assertThat(orderStatus(acceptedOrderId)).isEqualTo("CANCELLED");
        assertThat(autoCancelTrackCount(pendingOrderId)).isEqualTo(1);
        assertThat(autoCancelTrackCount(acceptedOrderId)).isEqualTo(1);
        assertThat(cancelTrackFromStatus(pendingOrderId)).isEqualTo("PENDING");
        assertThat(cancelTrackFromStatus(acceptedOrderId)).isEqualTo("ACCEPTED");
        assertThat(cancelTrackDescription(pendingOrderId)).contains("系统自动取消");
        assertThat(cancelTrackDescription(acceptedOrderId)).contains("系统自动取消");
        Long operatorId = jdbcTemplate.queryForObject(
                "SELECT operator_id FROM order_track WHERE order_id = ? AND to_status = 'CANCELLED'",
                Long.class, acceptedOrderId);
        assertThat(operatorId).isNull();

        // 再次扫描时这些订单已经是终态，不应重复取消或重复写轨迹
        assertThat(orderTimeoutService.cancelExpiredOrders()).isZero();
        assertThat(autoCancelTrackCount(pendingOrderId)).isEqualTo(1);
        assertThat(autoCancelTrackCount(acceptedOrderId)).isEqualTo(1);
    }

    @Test
    @DisplayName("仍在宽限期内的订单不会被自动取消")
    void ordersWithinGracePeriodShouldRemainOpen() throws Exception {
        Session publisher = login("student", "student123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        setExpectTime(orderId, LocalDateTime.now().minusMinutes(1).withNano(0));

        int cancelled = orderTimeoutService.cancelExpiredOrders();

        assertThat(cancelled).isZero();
        assertThat(orderStatus(orderId)).isEqualTo("PENDING");
        assertThat(autoCancelTrackCount(orderId)).isZero();
    }

    @Test
    @DisplayName("配送中等非 PENDING/ACCEPTED 订单不会被自动取消")
    void deliveringOrderShouldNotBeAutoCancelled() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + orderId + "/grab", runner.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/deliver", runner.token(), null));
        setExpectTime(orderId, LocalDateTime.now().minusMinutes(graceMinutes + 5).withNano(0));

        int cancelled = orderTimeoutService.cancelExpiredOrders();

        assertThat(cancelled).isZero();
        assertThat(orderStatus(orderId)).isEqualTo("DELIVERING");
        assertThat(autoCancelTrackCount(orderId)).isZero();
    }

    private void setExpectTime(long orderId, LocalDateTime expectTime) {
        jdbcTemplate.update(
                "UPDATE order_task SET expect_time = ? WHERE id = ?",
                Timestamp.valueOf(expectTime),
                orderId);
    }

    private int autoCancelTrackCount(long orderId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_track "
                        + "WHERE order_id = ? AND to_status = 'CANCELLED' AND description LIKE '%系统自动取消%'",
                Integer.class,
                orderId);
    }

    private String cancelTrackFromStatus(long orderId) {
        return jdbcTemplate.queryForObject(
                "SELECT from_status FROM order_track "
                        + "WHERE order_id = ? AND to_status = 'CANCELLED' AND description LIKE '%系统自动取消%'",
                String.class,
                orderId);
    }

    private String cancelTrackDescription(long orderId) {
        return jdbcTemplate.queryForObject(
                "SELECT description FROM order_track "
                        + "WHERE order_id = ? AND to_status = 'CANCELLED' AND description LIKE '%系统自动取消%'",
                String.class,
                orderId);
    }
}
