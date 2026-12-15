package com.campus.runner.integration;

import com.campus.runner.service.OrderTimeoutService;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("信用分规则与任务大厅展示集成测试")
class CreditScoreIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private OrderTimeoutService orderTimeoutService;

    @Value("${app.order.auto-cancel.grace-minutes:30}")
    private long graceMinutes;

    @Test
    @DisplayName("发布方取消订单按状态扣分，任务大厅展示扣分后的发布者信用分")
    void manualCancelShouldDeductCreditAndHallShouldExposePublisherCreditScore() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        assertThat(creditScore("student")).isEqualTo(100);

        long acceptedOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + acceptedOrderId + "/grab", runner.token(), null));
        expectOk(putJson("/api/order/" + acceptedOrderId + "/cancel", publisher.token(),
                Map.of("reason", "临时有事")));
        assertThat(orderStatus(acceptedOrderId)).isEqualTo("CANCELLED");
        assertThat(creditScore("student")).isEqualTo(98);
        assertThat(creditScore("runner01")).isEqualTo(100);

        long pendingOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + pendingOrderId + "/cancel", publisher.token(), null));
        assertThat(orderStatus(pendingOrderId)).isEqualTo("CANCELLED");
        assertThat(creditScore("student")).isEqualTo(97);

        long hallOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        JsonNode hall = expectOk(getJson("/api/order/hall?pageNum=1&pageSize=10", runner.token()));
        JsonNode hallItem = null;
        for (JsonNode item : hall.path("list")) {
            if (item.path("id").asLong() == hallOrderId) {
                hallItem = item;
                break;
            }
        }
        assertThat(hallItem).as("大厅中的订单").isNotNull();
        assertThat(hallItem.path("publisherCreditScore").asInt()).isEqualTo(97);
        assertThat(hallItem.has("contact")).isFalse();
    }

    @Test
    @DisplayName("超时自动取消对发布方和接单跑腿员扣分")
    void timeoutAutoCancelShouldDeductPublisherAndRunnerCredit() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        long pendingOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        long acceptedOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + acceptedOrderId + "/grab", runner.token(), null));

        LocalDateTime expiredTime = LocalDateTime.now().minusMinutes(graceMinutes + 5).withNano(0);
        setExpectTime(pendingOrderId, expiredTime);
        setExpectTime(acceptedOrderId, expiredTime);

        assertThat(orderTimeoutService.cancelExpiredOrders()).isEqualTo(2);
        assertThat(orderStatus(pendingOrderId)).isEqualTo("CANCELLED");
        assertThat(orderStatus(acceptedOrderId)).isEqualTo("CANCELLED");
        // 发布方：PENDING 超时 -2，ACCEPTED 超时 -2；接单跑腿员：ACCEPTED 超时 -5
        assertThat(creditScore("student")).isEqualTo(96);
        assertThat(creditScore("runner01")).isEqualTo(95);

        assertThat(orderTimeoutService.cancelExpiredOrders()).isZero();
        assertThat(creditScore("student")).isEqualTo(96);
        assertThat(creditScore("runner01")).isEqualTo(95);
    }

    private void setExpectTime(long orderId, LocalDateTime expectTime) {
        jdbcTemplate.update(
                "UPDATE order_task SET expect_time = ? WHERE id = ?",
                Timestamp.valueOf(expectTime),
                orderId);
    }
}
