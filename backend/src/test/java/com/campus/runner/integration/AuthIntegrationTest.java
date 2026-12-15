package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("认证与权限 MockMvc 集成测试")
class AuthIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("注册成功：密码以 BCrypt 密文保存")
    void registerShouldSucceedAndStoreBcryptPassword() throws Exception {
        JsonNode data = expectOk(postJson("/api/user/register", null,
                Map.of("username", "newuser",
                        "password", "newpass123",
                        "nickname", "新用户",
                        "phone", "13900000000")));

        assertThat(data.path("username").asText()).isEqualTo("newuser");
        assertThat(data.path("role").asText()).isEqualTo("USER");
        assertThat(data.path("certStatus").asInt()).isZero();
        assertThat(data.path("creditScore").asInt()).isEqualTo(100);
        assertThat(data.path("status").asInt()).isEqualTo(1);
        assertThat(data.has("password")).isFalse();

        String hash = jdbcTemplate.queryForObject(
                "SELECT password FROM sys_user WHERE username = ?", String.class, "newuser");
        assertThat(hash).isNotEqualTo("newpass123");
        assertThat(hash).startsWith("$2");
        assertThat(passwordEncoder.matches("newpass123", hash)).isTrue();
    }

    @Test
    @DisplayName("用户名重复注册返回 409")
    void duplicateUsernameShouldReturnConflict() throws Exception {
        expectError(postJson("/api/user/register", null,
                Map.of("username", "student", "password", "another-pass")), 409, "用户名已存在");

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE username = ?", Integer.class, "student");
        assertThat(count).isEqualTo(1);
    }

    @Test
    @DisplayName("登录成功并解析 JWT 中的 userId 与 role")
    void loginShouldReturnParsableToken() throws Exception {
        JsonNode data = expectOk(postJson("/api/user/login", null,
                Map.of("username", "student", "password", "student123")));

        assertThat(data.path("tokenType").asText()).isEqualTo("Bearer");
        String token = data.path("token").asText();
        assertThat(token).isNotBlank();
        long expectedUserId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_user WHERE username = ?", Long.class, "student");

        Claims claims = jwtUtil.parseToken(token);
        assertThat(jwtUtil.getUserId(claims)).isEqualTo(expectedUserId);
        assertThat(jwtUtil.getRole(claims)).isEqualTo("USER");
        assertThat(jwtUtil.getUserIdFromToken(token)).isEqualTo(expectedUserId);
        assertThat(jwtUtil.getRoleFromToken(token)).isEqualTo("USER");
        assertThat(data.path("user").path("username").asText()).isEqualTo("student");
        assertThat(data.path("user").has("password")).isFalse();
    }

    @Test
    @DisplayName("错误密码登录返回 HTTP 401 与 code=401")
    void wrongPasswordShouldReturnUnauthorized() throws Exception {
        JsonNode body = expectError(postJson("/api/user/login", null,
                Map.of("username", "student", "password", "wrong-password")), 401, "用户名或密码错误");
        assertThat(body.path("code").asInt()).isEqualTo(401);
    }

    @Test
    @DisplayName("未带 token 访问受保护接口返回 401")
    void protectedEndpointWithoutTokenShouldReturnUnauthorized() throws Exception {
        expectError(getJson("/api/user/info", null), 401, "未登录或 token 缺失");
        expectError(getJson("/api/order/hall", null), 401, "未登录或 token 缺失");
    }

    @Test
    @DisplayName("普通用户访问管理员接口返回 403")
    void normalUserShouldBeForbiddenFromAdminApi() throws Exception {
        Session student = login("student", "student123");
        expectError(getJson("/api/admin/user/list", student.token()), 403, "没有操作权限");
    }
}
