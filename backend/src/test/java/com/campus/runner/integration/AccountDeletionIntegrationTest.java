package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("账户注销（物理删除） MockMvc 集成测试")
class AccountDeletionIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("注销账户：物理删除用户行、旧 token 失效、原用户名可重新注册")
    void deleteAccountShouldPhysicallyRemoveUserAndFreeUsername() throws Exception {
        Session user = login("student2", "student123");
        long userId = user.userId();
        expectOk(putJson("/api/user/profile", user.token(),
                Map.of("avatar", "/uploads/avatar-test.png")));

        JsonNode deleted = expectOk(deleteJson("/api/user/account", user.token(),
                withSliderCaptcha(Map.of("password", "student123"))));
        assertThat(deleted.isNull()).isTrue();

        assertThat(userCountById(userId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE username = ?", Long.class, "student2")).isZero();

        expectError(getJson("/api/user/info", user.token()), 401, "账号已注销，请重新登录");
        expectError(getJson("/api/order/hall", user.token()), 401, "账号已注销，请重新登录");
        expectError(postJson("/api/user/login", null,
                Map.of("username", "student2", "password", "student123")), 401, "用户名或密码错误");

        JsonNode reRegistered = expectOk(postJson("/api/user/register", null,
                withSliderCaptcha(Map.of("username", "student2", "password", "Fresh#Pass123"))));
        assertThat(reRegistered.path("username").asText()).isEqualTo("student2");
        Long newId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_user WHERE username = ?", Long.class, "student2");
        assertThat(newId).isNotEqualTo(userId);
    }

    @Test
    @DisplayName("注销账户会物理删除该用户相关订单、轨迹、评价与联系消息，其他用户不受影响")
    void deleteAccountShouldRemoveRelatedOrdersReviewsTracksAndContactMessages() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        Session admin = login("admin", "admin123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + orderId + "/grab", runner.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/deliver", runner.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/confirm", runner.token(), null));
        expectOk(putJson("/api/order/" + orderId + "/confirm", publisher.token(), null));
        assertThat(orderStatus(orderId)).isEqualTo("DONE");

        expectOk(postJson("/api/review", publisher.token(),
                Map.of("order_id", orderId, "score", 5, "content", "好评")));
        assertThat(orderStatus(orderId)).isEqualTo("REVIEWED");
        expectOk(postJson("/api/contact", publisher.token(),
                Map.of("orderId", orderId, "content", "发布方就订单联系管理员")));
        expectOk(postJson("/api/contact", runner.token(),
                Map.of("orderId", orderId, "content", "接单方就订单联系管理员")));

        JsonNode messages = expectOk(getJson("/api/admin/contact/list?pageNum=1&pageSize=10", admin.token()));
        assertThat(messages.path("total").asLong()).isEqualTo(2);
        long messageId = messages.path("list").get(0).path("id").asLong();
        expectOk(putJson("/api/admin/contact/" + messageId + "/reply", admin.token(),
                Map.of("reply", "已收到，我们会核实处理")));

        expectOk(deleteJson("/api/user/account", publisher.token(),
                withSliderCaptcha(Map.of("password", "student123"))));

        assertThat(userCountById(publisher.userId())).isZero();
        assertThat(userCountById(runner.userId())).isEqualTo(1);
        assertThat(userCountById(admin.userId())).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_task WHERE id = ?", Long.class, orderId)).isZero();
        assertThat(countByOrder("order_track", orderId)).isZero();
        assertThat(countByOrder("review", orderId)).isZero();
        assertThat(countByOrder("contact_message", orderId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM review WHERE reviewer_id = ? OR reviewee_id = ?",
                Long.class, publisher.userId(), publisher.userId())).isZero();

        // 接单方仍可登录，但其“我接的单”已随订单物理删除而清空
        JsonNode taken = expectOk(getJson("/api/order/my-taken?pageNum=1&pageSize=10", runner.token()));
        assertThat(taken.path("total").asLong()).isZero();
    }

    @Test
    @DisplayName("注销账户需要正确密码和滑动验证码，失败时账户保持不变")
    void deleteAccountShouldRequirePasswordAndSliderCaptcha() throws Exception {
        Session user = login("student2", "student123");
        expectError(deleteJson("/api/user/account", user.token(),
                Map.of("password", "student123")), 400, "请先完成滑动验证");
        expectError(deleteJson("/api/user/account", user.token(),
                withSliderCaptcha(Map.of("password", "wrong-password"))), 400, "密码错误，无法注销账户");

        assertThat(userCountById(user.userId())).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT username FROM sys_user WHERE id = ?", String.class, user.userId())).isEqualTo("student2");
        expectOk(getJson("/api/user/info", user.token()));
    }

    @Test
    @DisplayName("存在进行中订单时拒绝注销账户")
    void deleteAccountShouldBeBlockedByActiveOrders() throws Exception {
        Session publisher = login("student", "student123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        assertThat(orderStatus(orderId)).isEqualTo("PENDING");

        expectError(deleteJson("/api/user/account", publisher.token(),
                withSliderCaptcha(Map.of("password", "student123"))), 409, "存在进行中的订单");

        assertThat(userCountById(publisher.userId())).isEqualTo(1);
        assertThat(orderStatus(orderId)).isEqualTo("PENDING");
    }

    @Test
    @DisplayName("管理员账号不支持自助注销")
    void adminShouldNotBeAllowedToDeleteOwnAccount() throws Exception {
        Session admin = login("admin", "admin123");
        expectError(deleteJson("/api/user/account", admin.token(),
                withSliderCaptcha(Map.of("password", "admin123"))), 403, "管理员账号不支持自助注销");
        assertThat(userCountById(admin.userId())).isEqualTo(1);
    }

    private long userCountById(long userId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE id = ?", Long.class, userId);
    }

    private long countByOrder(String table, long orderId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE order_id = ?", Long.class, orderId);
    }
}
