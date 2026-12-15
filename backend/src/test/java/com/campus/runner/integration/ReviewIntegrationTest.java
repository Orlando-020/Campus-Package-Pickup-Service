package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("双向评价与信用分 MockMvc 集成测试")
class ReviewIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("双方评价后订单变为 REVIEWED，信用分按 score-3 变化")
    void twoWayReviewShouldMarkOrderReviewedAndUpdateCreditScore() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");

        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + orderId + "/grab", runner.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/deliver", runner.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/confirm", publisher.token(), null));
        assertThat(orderStatus(orderId)).isEqualTo("DONE");
        assertThat(creditScore("student")).isEqualTo(100);
        assertThat(creditScore("runner01")).isEqualTo(100);

        JsonNode firstReview = expectOk(postJson("/api/review", publisher.token(),
                Map.of("order_id", orderId, "score", 5, "content", "服务很好")));
        assertThat(firstReview.path("roleType").asText()).isEqualTo("USER_TO_RUNNER");
        assertThat(firstReview.path("reviewerId").asLong()).isEqualTo(publisher.userId());
        assertThat(firstReview.path("revieweeId").asLong()).isEqualTo(runner.userId());
        assertThat(firstReview.path("score").asInt()).isEqualTo(5);
        assertThat(firstReview.path("content").asText()).isEqualTo("服务很好");
        assertThat(orderStatus(orderId)).isEqualTo("DONE");
        assertThat(creditScore("runner01")).isEqualTo(102);

        JsonNode secondReview = expectOk(postJson("/api/review", runner.token(),
                Map.of("order_id", orderId, "score", 1, "content", "沟通一般")));
        assertThat(secondReview.path("roleType").asText()).isEqualTo("RUNNER_TO_USER");
        assertThat(secondReview.path("reviewerId").asLong()).isEqualTo(runner.userId());
        assertThat(secondReview.path("revieweeId").asLong()).isEqualTo(publisher.userId());
        assertThat(secondReview.path("score").asInt()).isEqualTo(1);

        assertThat(orderStatus(orderId)).isEqualTo("REVIEWED");
        assertThat(creditScore("student")).isEqualTo(98);
        assertThat(creditScore("runner01")).isEqualTo(102);

        Integer finalizationTrackCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_track WHERE order_id = ? "
                        + "AND from_status = 'DONE' AND to_status = 'REVIEWED' AND description = ?",
                Integer.class, orderId, "双方评价完成");
        assertThat(finalizationTrackCount).isEqualTo(1);

        JsonNode reviews = expectOk(getJson("/api/review/order/" + orderId, publisher.token()));
        assertThat(reviews.size()).isEqualTo(2);

        JsonNode publisherInfo = expectOk(getJson("/api/user/info", publisher.token()));
        assertThat(publisherInfo.path("creditScore").asInt()).isEqualTo(98);
        JsonNode runnerInfo = expectOk(getJson("/api/user/info", runner.token()));
        assertThat(runnerInfo.path("creditScore").asInt()).isEqualTo(102);
    }
}
