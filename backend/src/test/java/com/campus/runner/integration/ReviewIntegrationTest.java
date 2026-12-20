package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("发布方评价跑腿员与信誉分 MockMvc 集成测试")
class ReviewIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("发布方 5 星评价后订单进入 REVIEWED，信誉分最高 100")
    void publisherReviewShouldMarkOrderReviewedAndCapCreditAt100() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        long orderId = createDeliveringOrder(publisher.token(), runner.token());
        expectOk(putJson("/api/order/" + orderId + "/confirm", publisher.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/confirm", runner.token(), null));
        assertThat(orderStatus(orderId)).isEqualTo("DONE");
        assertThat(creditScore("student")).isEqualTo(100);
        assertThat(creditScore("runner01")).isEqualTo(100);

        JsonNode review = expectOk(postJson("/api/review", publisher.token(),
                Map.of("order_id", orderId, "score", 5, "content", "服务很好")));
        assertThat(review.path("roleType").asText()).isEqualTo("USER_TO_RUNNER");
        assertThat(review.path("reviewerId").asLong()).isEqualTo(publisher.userId());
        assertThat(review.path("revieweeId").asLong()).isEqualTo(runner.userId());
        assertThat(review.path("score").asInt()).isEqualTo(5);
        assertThat(review.path("content").asText()).isEqualTo("服务很好");

        // 仅发布方评价一次订单即到达 REVIEWED；5 星 +2 不会突破 100 分上限
        assertThat(orderStatus(orderId)).isEqualTo("REVIEWED");
        assertThat(creditScore("runner01")).isEqualTo(100);
        assertThat(creditScore("student")).isEqualTo(100);
        Integer finalizationTrackCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_track WHERE order_id = ? "
                        + "AND from_status = 'DONE' AND to_status = 'REVIEWED' AND description = ?",
                Integer.class, orderId, "发布方评价完成");
        assertThat(finalizationTrackCount).isEqualTo(1);

        JsonNode reviews = expectOk(getJson("/api/review/order/" + orderId, publisher.token()));
        assertThat(reviews.size()).isEqualTo(1);
        JsonNode publisherInfo = expectOk(getJson("/api/user/info", publisher.token()));
        assertThat(publisherInfo.path("creditScore").asInt()).isEqualTo(100);
        JsonNode runnerInfo = expectOk(getJson("/api/user/info", runner.token()));
        assertThat(runnerInfo.path("creditScore").asInt()).isEqualTo(100);
    }

    @Test
    @DisplayName("跑腿员不能评价发布方；发布方好评仍可使低于上限的信誉分 +2")
    void runnerCannotReviewPublisherAndGoodReviewShouldRaiseRunnerCredit() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        long orderId = createDeliveringOrder(publisher.token(), runner.token());
        expectOk(putJson("/api/order/" + orderId + "/confirm", publisher.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/confirm", runner.token(), null));
        assertThat(orderStatus(orderId)).isEqualTo("DONE");
        jdbcTemplate.update("UPDATE sys_user SET credit_score = 98 WHERE username = 'runner01'");

        expectError(postJson("/api/review", runner.token(),
                Map.of("order_id", orderId, "score", 1, "content", "试图给发布方差评")),
                403, "仅发布方可以评价接单跑腿员");
        assertThat(orderStatus(orderId)).isEqualTo("DONE");
        assertThat(creditScore("student")).isEqualTo(100);
        assertThat(creditScore("runner01")).isEqualTo(98);
        assertThat(expectOk(getJson("/api/review/order/" + orderId, publisher.token())).size()).isZero();

        JsonNode review = expectOk(postJson("/api/review", publisher.token(),
                Map.of("order_id", orderId, "score", 5, "content", "配送很及时")));
        assertThat(review.path("roleType").asText()).isEqualTo("USER_TO_RUNNER");
        assertThat(orderStatus(orderId)).isEqualTo("REVIEWED");
        assertThat(creditScore("runner01")).isEqualTo(100);
        assertThat(creditScore("student")).isEqualTo(100);
        assertThat(expectOk(getJson("/api/review/order/" + orderId, publisher.token())).size()).isEqualTo(1);
    }

    private long createDeliveringOrder(String publisherToken, String runnerToken) throws Exception {
        long orderId = publishDefaultOrder(publisherToken).path("id").asLong();
        expectOk(putJson("/api/order/" + orderId + "/grab", runnerToken, null));
        expectOk(putJson("/api/order/" + orderId + "/deliver", runnerToken, null));
        return orderId;
    }
}
