package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("订单与并发 MockMvc 集成测试")
class OrderIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("发单 → 任务大厅可见 → 抢单成功的正常流程")
    void publishHallGrabShouldCompleteNormalFlow() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");

        JsonNode order = publishDefaultOrder(publisher.token());
        long orderId = order.path("id").asLong();
        assertThat(order.path("status").asText()).isEqualTo("PENDING");
        assertThat(order.path("publisherId").asLong()).isEqualTo(publisher.userId());
        assertThat(order.path("tracks").size()).isEqualTo(1);
        assertThat(order.path("tracks").get(0).path("description").asText()).isEqualTo("创建");
        assertThat(order.path("tracks").get(0).path("toStatus").asText()).isEqualTo("PENDING");

        JsonNode hall = expectOk(getJson("/api/order/hall?pageNum=1&pageSize=10", runner.token()));
        assertThat(hall.path("total").asLong()).isEqualTo(1);
        assertThat(hall.path("list").size()).isEqualTo(1);
        JsonNode hallItem = hall.path("list").get(0);
        assertThat(hallItem.path("id").asLong()).isEqualTo(orderId);
        assertThat(hallItem.has("contact")).isFalse();
        assertThat(hallItem.has("remark")).isFalse();

        JsonNode grabbed = expectOk(putJson("/api/order/" + orderId + "/grab", runner.token(), null));
        assertThat(grabbed.path("status").asText()).isEqualTo("ACCEPTED");
        assertThat(grabbed.path("runnerId").asLong()).isEqualTo(runner.userId());
        assertThat(grabbed.path("version").asInt()).isEqualTo(1);
        assertThat(grabbed.path("tracks").size()).isEqualTo(2);
        JsonNode grabTrack = grabbed.path("tracks").get(1);
        assertThat(grabTrack.path("description").asText()).isEqualTo("抢单成功");
        assertThat(grabTrack.path("fromStatus").asText()).isEqualTo("PENDING");
        assertThat(grabTrack.path("toStatus").asText()).isEqualTo("ACCEPTED");
        assertThat(grabTrack.path("operatorId").asLong()).isEqualTo(runner.userId());

        assertThat(orderStatus(orderId)).isEqualTo("ACCEPTED");
        Long dbRunnerId = jdbcTemplate.queryForObject(
                "SELECT runner_id FROM order_task WHERE id = ?", Long.class, orderId);
        assertThat(dbRunnerId).isEqualTo(runner.userId());
    }

    @Test
    @DisplayName("接单后任务信息仍保留在任务大厅；双方确认完成后退出大厅；取消后不展示")
    void acceptedOrderShouldRemainInHallUntilBothPartiesConfirmDone() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        Session otherRunner = login("runner02", "runner123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();

        expectOk(putJson("/api/order/" + orderId + "/grab", runner.token(), null));
        JsonNode hall = expectOk(getJson("/api/order/hall?pageNum=1&pageSize=10", otherRunner.token()));
        assertThat(hall.path("total").asLong()).isEqualTo(1);
        JsonNode item = hall.path("list").get(0);
        assertThat(item.path("id").asLong()).isEqualTo(orderId);
        assertThat(item.path("status").asText()).isEqualTo("ACCEPTED");
        assertThat(item.path("runnerId").asLong()).isEqualTo(runner.userId());
        assertThat(item.path("taskTypeName").asText()).isEqualTo("取快递");
        assertThat(item.path("publisherId").asLong()).isEqualTo(publisher.userId());
        assertThat(item.path("reward").asDouble()).isEqualTo(15.50);
        assertThat(item.path("pickupAddr").asText()).isEqualTo("菜鸟驿站A");
        assertThat(item.path("deliveryAddr").asText()).isEqualTo("1号宿舍楼");
        assertThat(item.path("expectTime").asText()).isNotBlank();
        assertThat(item.path("publisherCreditScore").asInt()).isEqualTo(100);
        assertThat(item.has("contact")).isFalse();
        assertThat(item.has("remark")).isFalse();

        // 接单后仍展示任务信息，但其他跑腿员不能再抢已接单任务
        expectError(putJson("/api/order/" + orderId + "/grab", otherRunner.token(), null),
                409, "手慢了已被抢");
        assertThat(orderStatus(orderId)).isEqualTo("ACCEPTED");

        expectOk(putJson("/api/order/" + orderId + "/deliver", runner.token(), null));
        JsonNode deliveringHall = expectOk(getJson("/api/order/hall?pageNum=1&pageSize=10", runner.token()));
        assertThat(deliveringHall.path("list").get(0).path("status").asText()).isEqualTo("DELIVERING");

        expectOk(putJson("/api/order/" + orderId + "/confirm", runner.token(), null));
        JsonNode afterRunnerConfirm = expectOk(getJson("/api/order/hall?pageNum=1&pageSize=10", otherRunner.token()));
        assertThat(afterRunnerConfirm.path("total").asLong()).isEqualTo(1);
        assertThat(afterRunnerConfirm.path("list").get(0).path("status").asText()).isEqualTo("DELIVERING");

        expectOk(putJson("/api/order/" + orderId + "/confirm", publisher.token(), null));
        JsonNode completedHall = expectOk(getJson("/api/order/hall?pageNum=1&pageSize=10", otherRunner.token()));
        assertThat(completedHall.path("total").asLong()).isZero();
        assertThat(completedHall.path("list").size()).isZero();

        // 完成后退出大厅，但仍保留在双方的“我的订单”中，供查看历史与发布方评价
        JsonNode myPublished = expectOk(getJson("/api/order/my-published?pageNum=1&pageSize=10", publisher.token()));
        assertThat(myPublished.path("total").asLong()).isEqualTo(1);
        assertThat(myPublished.path("list").get(0).path("id").asLong()).isEqualTo(orderId);
        assertThat(myPublished.path("list").get(0).path("status").asText()).isEqualTo("DONE");
        JsonNode myTaken = expectOk(getJson("/api/order/my-taken?pageNum=1&pageSize=10", runner.token()));
        assertThat(myTaken.path("total").asLong()).isEqualTo(1);
        assertThat(myTaken.path("list").get(0).path("id").asLong()).isEqualTo(orderId);
        assertThat(myTaken.path("list").get(0).path("status").asText()).isEqualTo("DONE");

        long cancelledId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + cancelledId + "/cancel", publisher.token(), null));
        JsonNode afterCancelHall = expectOk(getJson("/api/order/hall?pageNum=1&pageSize=10", otherRunner.token()));
        assertThat(afterCancelHall.path("total").asLong()).isZero();
        assertThat(afterCancelHall.path("list").size()).isZero();
    }

    @Test
    @DisplayName("两个跑腿员并发抢同一订单时只有一个成功（乐观锁）")
    void concurrentGrabOnlyOneRunnerShouldSucceed() throws Exception {
        Session publisher = login("student", "student123");
        Session runner1 = login("runner01", "runner123");
        Session runner2 = login("runner02", "runner123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<MvcResult> first = executor.submit(() -> {
                ready.countDown();
                start.await(5, TimeUnit.SECONDS);
                return putJson("/api/order/" + orderId + "/grab", runner1.token(), null);
            });
            Future<MvcResult> second = executor.submit(() -> {
                ready.countDown();
                start.await(5, TimeUnit.SECONDS);
                return putJson("/api/order/" + orderId + "/grab", runner2.token(), null);
            });

            try {
                assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
                start.countDown();
                MvcResult result1 = first.get(15, TimeUnit.SECONDS);
                MvcResult result2 = second.get(15, TimeUnit.SECONDS);

                List<Integer> httpStatuses = List.of(
                        result1.getResponse().getStatus(),
                        result2.getResponse().getStatus());
                assertThat(httpStatuses).containsExactlyInAnyOrder(200, 409);

                boolean firstWon = result1.getResponse().getStatus() == 200;
                MvcResult successResult = firstWon ? result1 : result2;
                MvcResult conflictResult = firstWon ? result2 : result1;
                long winnerId = firstWon ? runner1.userId() : runner2.userId();

                JsonNode accepted = expectOk(successResult);
                assertThat(accepted.path("status").asText()).isEqualTo("ACCEPTED");
                assertThat(accepted.path("runnerId").asLong()).isEqualTo(winnerId);
                expectError(conflictResult, 409, "手慢了已被抢");

                assertThat(orderStatus(orderId)).isEqualTo("ACCEPTED");
                Long dbRunnerId = jdbcTemplate.queryForObject(
                        "SELECT runner_id FROM order_task WHERE id = ?", Long.class, orderId);
                assertThat(dbRunnerId).isEqualTo(winnerId);
                Integer version = jdbcTemplate.queryForObject(
                        "SELECT version FROM order_task WHERE id = ?", Integer.class, orderId);
                assertThat(version).isEqualTo(1);
                Integer acceptedTrackCount = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM order_track WHERE order_id = ? AND to_status = 'ACCEPTED'",
                        Integer.class, orderId);
                assertThat(acceptedTrackCount).isEqualTo(1);
            } finally {
                start.countDown();
                executor.shutdownNow();
            }
        }
    }

    @Test
    @DisplayName("非法状态流转：PENDING 直接确认完成返回 409")
    void pendingOrderConfirmShouldBeRejected() throws Exception {
        Session publisher = login("student", "student123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();

        expectError(putJson("/api/order/" + orderId + "/confirm", publisher.token(), null),
                409, "当前订单状态不允许确认完成");

        assertThat(orderStatus(orderId)).isEqualTo("PENDING");
        Integer trackCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_track WHERE order_id = ?", Integer.class, orderId);
        assertThat(trackCount).isEqualTo(1);
    }

    @Test
    @DisplayName("发布方先确认收货即默认送达并 DONE；跑腿员先确认送达仍需发布方确认")
    void deliveringOrderShouldRequireBothPartiesConfirmation() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");

        long publisherFirstOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + publisherFirstOrderId + "/grab", runner.token(), null));
        expectOk(putJson("/api/order/" + publisherFirstOrderId + "/deliver", runner.token(), null));

        JsonNode publisherConfirmed = expectOk(putJson(
                "/api/order/" + publisherFirstOrderId + "/confirm", publisher.token(), null));
        assertThat(publisherConfirmed.path("status").asText()).isEqualTo("DONE");
        assertThat(publisherConfirmed.path("publisherConfirmTime").asText()).isNotBlank();
        assertThat(publisherConfirmed.path("runnerConfirmTime").asText()).isNotBlank();
        assertThat(publisherConfirmed.path("runnerConfirmTime").asText())
                .isEqualTo(publisherConfirmed.path("publisherConfirmTime").asText());
        assertThat(orderStatus(publisherFirstOrderId)).isEqualTo("DONE");
        Integer defaultDeliveryTrackCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_track WHERE order_id = ? AND from_status = 'DELIVERING' "
                        + "AND to_status = 'DONE' AND description = ?",
                Integer.class, publisherFirstOrderId, "发布方确认收货，默认送达完成");
        assertThat(defaultDeliveryTrackCount).isEqualTo(1);

        expectError(putJson("/api/order/" + publisherFirstOrderId + "/confirm", publisher.token(), null),
                409, "当前订单状态不允许确认完成");
        expectError(putJson("/api/order/" + publisherFirstOrderId + "/confirm", runner.token(), null),
                409, "当前订单状态不允许确认完成");
        assertThat(orderStatus(publisherFirstOrderId)).isEqualTo("DONE");

        // 反向顺序：跑腿员先确认送达，此时仍待发布方确认；发布方确认后才完成
        long runnerFirstOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + runnerFirstOrderId + "/grab", runner.token(), null));
        expectOk(putJson("/api/order/" + runnerFirstOrderId + "/deliver", runner.token(), null));

        JsonNode runnerConfirmed = expectOk(putJson(
                "/api/order/" + runnerFirstOrderId + "/confirm", runner.token(), null));
        assertThat(runnerConfirmed.path("status").asText()).isEqualTo("DELIVERING");
        assertThat(runnerConfirmed.path("runnerConfirmTime").asText()).isNotBlank();
        assertThat(runnerConfirmed.hasNonNull("publisherConfirmTime")).isFalse();
        assertThat(orderStatus(runnerFirstOrderId)).isEqualTo("DELIVERING");

        expectError(putJson("/api/order/" + runnerFirstOrderId + "/confirm", runner.token(), null),
                409, "您已确认送达");

        JsonNode publisherSecondConfirmed = expectOk(putJson(
                "/api/order/" + runnerFirstOrderId + "/confirm", publisher.token(), null));
        assertThat(publisherSecondConfirmed.path("status").asText()).isEqualTo("DONE");
        assertThat(publisherSecondConfirmed.path("publisherConfirmTime").asText()).isNotBlank();
        assertThat(publisherSecondConfirmed.path("runnerConfirmTime").asText()).isNotBlank();
        assertThat(orderStatus(runnerFirstOrderId)).isEqualTo("DONE");
        Integer completionTrackCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_track WHERE order_id = ? AND from_status = 'DELIVERING' "
                        + "AND to_status = 'DONE' AND description = ?",
                Integer.class, runnerFirstOrderId, "双方确认完成");
        assertThat(completionTrackCount).isEqualTo(1);
    }

    @Test
    @DisplayName("越权：A 用户取消或确认 B 用户发布的订单会被拒绝")
    void otherUserCannotCancelOrConfirmPublisherOrder() throws Exception {
        Session publisher = login("student", "student123");
        Session otherUser = login("student2", "student123");
        Session runner = login("runner01", "runner123");

        long pendingOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectError(putJson("/api/order/" + pendingOrderId + "/cancel", otherUser.token(), null),
                403, "只能操作自己发布的订单");
        assertThat(orderStatus(pendingOrderId)).isEqualTo("PENDING");

        long deliveringOrderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + deliveringOrderId + "/grab", runner.token(), null));
        expectOk(putJson("/api/order/" + deliveringOrderId + "/deliver", runner.token(), null));
        assertThat(orderStatus(deliveringOrderId)).isEqualTo("DELIVERING");

        expectError(putJson("/api/order/" + deliveringOrderId + "/confirm", otherUser.token(), null),
                403, "只有订单发布方或接单跑腿员可以确认");
        assertThat(orderStatus(deliveringOrderId)).isEqualTo("DELIVERING");
    }
}
