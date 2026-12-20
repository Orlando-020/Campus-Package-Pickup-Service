package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("账户注销 MockMvc 集成测试")
class AccountDeletionIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("注销账户：匿名化资料、旧 token 失效、原用户名可重新注册")
    void deleteAccountShouldAnonymizeAndInvalidateTokenAndFreeUsername() throws Exception {
        Session user = login("student2", "student123");
        long userId = user.userId();
        expectOk(putJson("/api/user/profile", user.token(),
                Map.of("avatar", "/uploads/avatar-test.png")));

        JsonNode deleted = expectOk(deleteJson("/api/user/account", user.token(),
                withSliderCaptcha(Map.of("password", "student123"))));
        assertThat(deleted.isNull()).isTrue();

        String newUsername = jdbcTemplate.queryForObject(
                "SELECT username FROM sys_user WHERE id = ?", String.class, userId);
        assertThat(newUsername).isNotEqualTo("student2");
        assertThat(newUsername).startsWith("deleted_");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT nickname FROM sys_user WHERE id = ?", String.class, userId)).isEqualTo("已注销用户");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT phone FROM sys_user WHERE id = ?", String.class, userId)).isNull();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT avatar FROM sys_user WHERE id = ?", String.class, userId)).isNull();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM sys_user WHERE id = ?", Integer.class, userId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT deleted FROM sys_user WHERE id = ?", Integer.class, userId)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT deleted_at FROM sys_user WHERE id = ?", Timestamp.class, userId)).isNotNull();
        String encodedPassword = jdbcTemplate.queryForObject(
                "SELECT password FROM sys_user WHERE id = ?", String.class, userId);
        assertThat(passwordEncoder.matches("student123", encodedPassword)).isFalse();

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
    @DisplayName("注销账户需要正确密码和滑动验证码，失败时账户保持不变")
    void deleteAccountShouldRequirePasswordAndSliderCaptcha() throws Exception {
        Session user = login("student2", "student123");
        expectError(deleteJson("/api/user/account", user.token(),
                Map.of("password", "student123")), 400, "请先完成滑动验证");
        expectError(deleteJson("/api/user/account", user.token(),
                withSliderCaptcha(Map.of("password", "wrong-password"))), 400, "密码错误，无法注销账户");

        assertThat(jdbcTemplate.queryForObject(
                "SELECT username FROM sys_user WHERE id = ?", String.class, user.userId())).isEqualTo("student2");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT deleted FROM sys_user WHERE id = ?", Integer.class, user.userId())).isZero();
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

        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM sys_user WHERE id = ?", Integer.class, publisher.userId())).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT deleted FROM sys_user WHERE id = ?", Integer.class, publisher.userId())).isZero();
        assertThat(orderStatus(orderId)).isEqualTo("PENDING");
    }

    @Test
    @DisplayName("管理员账号不支持自助注销")
    void adminShouldNotBeAllowedToDeleteOwnAccount() throws Exception {
        Session admin = login("admin", "admin123");
        expectError(deleteJson("/api/user/account", admin.token(),
                withSliderCaptcha(Map.of("password", "admin123"))), 403, "管理员账号不支持自助注销");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT deleted FROM sys_user WHERE id = ?", Integer.class, admin.userId())).isZero();
    }
}
