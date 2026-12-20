package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("管理员更改订单状态 MockMvc 集成测试")
class AdminOrderStatusIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("管理员可强制更改任意有效状态、写入管理员轨迹并补记 DONE 确认时间")
    void adminShouldChangeOrderStatusAndWriteTrack() throws Exception {
        Session publisher = login("student", "student123");
        Session admin = login("admin", "admin123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();

        JsonNode changed = expectOk(putJson("/api/admin/order/" + orderId + "/status", admin.token(),
                Map.of("status", "DONE")));
        assertThat(changed.path("status").asText()).isEqualTo("DONE");
        assertThat(changed.path("version").asInt()).isEqualTo(1);
        assertThat(changed.path("publisherConfirmTime").asText()).isNotBlank();
        assertThat(changed.path("runnerConfirmTime").asText()).isNotBlank();
        assertThat(changed.path("runnerConfirmTime").asText())
                .isEqualTo(changed.path("publisherConfirmTime").asText());
        assertThat(orderStatus(orderId)).isEqualTo("DONE");

        JsonNode tracks = changed.path("tracks");
        JsonNode adminTrack = tracks.get(tracks.size() - 1);
        assertThat(adminTrack.path("fromStatus").asText()).isEqualTo("PENDING");
        assertThat(adminTrack.path("toStatus").asText()).isEqualTo("DONE");
        assertThat(adminTrack.path("description").asText()).contains("管理员调整订单状态");
        assertThat(adminTrack.path("operatorId").asLong()).isEqualTo(admin.userId());
        assertThat(changed.path("tracks").size()).isEqualTo(2);

        // 相同状态重复设置保持幂等：不再新增轨迹或版本
        JsonNode same = expectOk(putJson("/api/admin/order/" + orderId + "/status", admin.token(),
                Map.of("status", "DONE")));
        assertThat(same.path("status").asText()).isEqualTo("DONE");
        assertThat(same.path("version").asInt()).isEqualTo(1);
        assertThat(same.path("tracks").size()).isEqualTo(2);

        // 管理员可不受普通用户状态机限制调整终态/回退状态
        JsonNode reopened = expectOk(putJson("/api/admin/order/" + orderId + "/status", admin.token(),
                Map.of("status", "DELIVERING")));
        assertThat(reopened.path("status").asText()).isEqualTo("DELIVERING");
        assertThat(reopened.path("version").asInt()).isEqualTo(2);
        assertThat(orderStatus(orderId)).isEqualTo("DELIVERING");
    }

    @Test
    @DisplayName("非管理员不能更改订单状态，非法状态 400，订单不存在 404")
    void adminStatusChangeShouldValidateRoleStatusAndExistence() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        Session admin = login("admin", "admin123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();

        expectError(putJson("/api/admin/order/" + orderId + "/status", publisher.token(),
                Map.of("status", "CANCELLED")), 403, "没有操作权限");
        expectError(putJson("/api/admin/order/" + orderId + "/status", runner.token(),
                Map.of("status", "CANCELLED")), 403, "没有操作权限");
        expectError(putJson("/api/admin/order/" + orderId + "/status", admin.token(),
                Map.of("status", "UNKNOWN")), 400, "status 参数不合法");
        expectError(putJson("/api/admin/order/" + orderId + "/status", admin.token(),
                Map.of("status", "  ")), 400, "订单状态不能为空");
        expectError(putJson("/api/admin/order/999999/status", admin.token(),
                Map.of("status", "CANCELLED")), 404, "订单不存在");
        assertThat(orderStatus(orderId)).isEqualTo("PENDING");
    }
}
