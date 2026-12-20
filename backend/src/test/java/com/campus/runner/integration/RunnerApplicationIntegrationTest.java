package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("成为接单方必须提供电话与管理员驳回审核 MockMvc 集成测试")
class RunnerApplicationIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("直接注册 RUNNER 必须填写电话；有电话时可注册为已认证跑腿员")
    void runnerRegistrationShouldRequirePhone() throws Exception {
        expectError(postJson("/api/user/register", null, withSliderCaptcha(Map.of(
                "username", "runner_phone_required",
                "password", "Runner#Pass123",
                "role", "RUNNER"))), 400, "注册跑腿员必须提供电话");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE username = ?", Long.class, "runner_phone_required")).isZero();

        JsonNode registered = expectOk(postJson("/api/user/register", null, withSliderCaptcha(Map.of(
                "username", "runner_phone_required",
                "password", "Runner#Pass123",
                "phone", "13900001111",
                "role", "RUNNER"))));
        assertThat(registered.path("role").asText()).isEqualTo("RUNNER");
        assertThat(registered.path("certStatus").asInt()).isEqualTo(2);
        assertThat(registered.path("phone").asText()).isEqualTo("13900001111");
    }

    @Test
    @DisplayName("无电话不能申请/设为跑腿员；提供电话后管理员可驳回、申请人可重新申请并通过")
    void phonelessUserCannotApplyAndAdminCanRejectApplication() throws Exception {
        String username = "runner_phone_test";
        expectOk(postJson("/api/user/register", null, withSliderCaptcha(Map.of(
                "username", username, "password", "User#Pass123"))));
        Session applicant = login(username, "User#Pass123");
        Session admin = login("admin", "admin123");

        expectError(postJson("/api/user/runner/apply", applicant.token(), null),
                400, "申请成为跑腿员必须提供电话");
        expectError(postJson("/api/user/runner/apply", applicant.token(), Map.of("phone", "  ")),
                400, "申请成为跑腿员必须提供电话");
        expectError(putJson("/api/admin/user/" + applicant.userId() + "/role", admin.token(),
                Map.of("role", "RUNNER")), 400, "该用户未提供电话，不能设为跑腿员");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT cert_status FROM sys_user WHERE id = ?", Integer.class, applicant.userId())).isZero();

        JsonNode applied = expectOk(postJson("/api/user/runner/apply", applicant.token(),
                Map.of("phone", "13900002222")));
        assertThat(applied.path("role").asText()).isEqualTo("USER");
        assertThat(applied.path("certStatus").asInt()).isEqualTo(1);
        assertThat(applied.path("phone").asText()).isEqualTo("13900002222");

        JsonNode pending = expectOk(getJson("/api/admin/runner/pending", admin.token()));
        assertThat(pending.findValuesAsText("username")).contains(username);

        JsonNode rejected = expectOk(putJson("/api/admin/runner/" + applicant.userId() + "/cert",
                admin.token(), Map.of("pass", false)));
        assertThat(rejected.path("role").asText()).isEqualTo("USER");
        assertThat(rejected.path("certStatus").asInt()).isEqualTo(3);
        assertThat(rejected.path("phone").asText()).isEqualTo("13900002222");

        JsonNode reapplied = expectOk(postJson("/api/user/runner/apply", applicant.token(), null));
        assertThat(reapplied.path("certStatus").asInt()).isEqualTo(1);
        JsonNode approved = expectOk(putJson("/api/admin/runner/" + applicant.userId() + "/cert",
                admin.token(), Map.of("pass", true)));
        assertThat(approved.path("role").asText()).isEqualTo("RUNNER");
        assertThat(approved.path("certStatus").asInt()).isEqualTo(2);
    }

    @Test
    @DisplayName("历史遗留的无电话待审核申请也不能被审核通过")
    void legacyPendingApplicationWithoutPhoneCannotBeApproved() throws Exception {
        jdbcTemplate.update("UPDATE sys_user SET phone = NULL, cert_status = 1 WHERE username = 'student2'");
        long userId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_user WHERE username = 'student2'", Long.class);
        Session admin = login("admin", "admin123");

        expectError(putJson("/api/admin/runner/" + userId + "/cert", admin.token(),
                Map.of("pass", true)), 400, "申请人未提供电话，无法通过认证");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT cert_status FROM sys_user WHERE id = ?", Integer.class, userId)).isEqualTo(1);

        expectOk(putJson("/api/admin/runner/" + userId + "/cert", admin.token(), Map.of("pass", false)));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT cert_status FROM sys_user WHERE id = ?", Integer.class, userId)).isEqualTo(3);
    }
}
