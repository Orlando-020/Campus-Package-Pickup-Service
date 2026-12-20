package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("发布方/接单方联系管理员与管理员回复 MockMvc 集成测试")
class ContactAdminIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("发布方和接单方可联系管理员：管理员查看并回复、双方各自查看自己的留言与回复")
    void publisherAndRunnerCanContactAdminAndReadReply() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");
        Session outsider = login("student2", "student123");
        Session admin = login("admin", "admin123");
        long orderId = publishDefaultOrder(publisher.token()).path("id").asLong();
        expectOk(putJson("/api/order/" + orderId + "/grab", runner.token(), null));

        JsonNode publisherMessage = expectOk(postJson("/api/contact", publisher.token(),
                Map.of("orderId", orderId, "content", "发布方：联系不上接单方，请管理员协助")));
        assertThat(publisherMessage.path("userId").asLong()).isEqualTo(publisher.userId());
        assertThat(publisherMessage.path("username").asText()).isEqualTo("student");
        assertThat(publisherMessage.path("userRole").asText()).isEqualTo("USER");
        assertThat(publisherMessage.path("orderId").asLong()).isEqualTo(orderId);
        assertThat(publisherMessage.path("orderNo").asText()).isEqualTo(
                expectOk(getJson("/api/order/" + orderId, publisher.token())).path("orderNo").asText());
        assertThat(publisherMessage.path("content").asText()).isEqualTo("发布方：联系不上接单方，请管理员协助");
        assertThat(publisherMessage.path("status").asText()).isEqualTo("PENDING");
        assertThat(publisherMessage.hasNonNull("reply")).isFalse();

        JsonNode runnerMessage = expectOk(postJson("/api/contact", runner.token(),
                Map.of("order_id", orderId, "content", "接单方：无法联系发布方，请协助")));
        assertThat(runnerMessage.path("userId").asLong()).isEqualTo(runner.userId());
        assertThat(runnerMessage.path("userRole").asText()).isEqualTo("RUNNER");
        assertThat(runnerMessage.path("orderId").asLong()).isEqualTo(orderId);

        expectError(postJson("/api/contact", outsider.token(),
                Map.of("orderId", orderId, "content", "非订单参与方留言")), 403, "只能就自己参与的订单联系管理员");
        expectError(postJson("/api/contact", publisher.token(),
                Map.of("orderId", orderId, "content", "   ")), 400, "留言内容不能为空");
        expectError(postJson("/api/contact", publisher.token(),
                Map.of("orderId", orderId, "content", "a".repeat(501))), 400, "留言内容长度不能超过 500");
        expectError(postJson("/api/contact", publisher.token(),
                Map.of("orderId", 999999, "content", "不存在订单的留言")), 404, "订单不存在");

        JsonNode publisherMine = expectOk(getJson("/api/contact/my", publisher.token()));
        assertThat(publisherMine.size()).isEqualTo(1);
        assertThat(publisherMine.get(0).path("content").asText()).contains("发布方");
        JsonNode runnerMine = expectOk(getJson("/api/contact/my?orderId=" + orderId, runner.token()));
        assertThat(runnerMine.size()).isEqualTo(1);
        assertThat(runnerMine.get(0).path("content").asText()).contains("接单方");
        assertThat(expectOk(getJson("/api/contact/my", outsider.token())).size()).isZero();

        JsonNode allMessages = expectOk(getJson("/api/admin/contact/list?pageNum=1&pageSize=10", admin.token()));
        assertThat(allMessages.path("total").asLong()).isEqualTo(2);
        assertThat(allMessages.path("list").size()).isEqualTo(2);
        JsonNode firstMessage = findByContent(allMessages.path("list"), "发布方：联系不上接单方，请管理员协助");
        assertThat(firstMessage).isNotNull();
        assertThat(firstMessage.path("username").asText()).isEqualTo("student");
        assertThat(firstMessage.path("orderNo").asText()).isNotBlank();

        expectError(putJson("/api/admin/contact/" + firstMessage.path("id").asLong() + "/reply",
                publisher.token(), Map.of("reply", "普通用户不能回复")), 403, "没有操作权限");
        expectError(putJson("/api/admin/contact/" + firstMessage.path("id").asLong() + "/reply",
                admin.token(), Map.of("reply", "  ")), 400, "回复内容不能为空");
        expectError(putJson("/api/admin/contact/999999/reply", admin.token(),
                Map.of("reply", "不存在")), 404, "联系消息不存在");

        JsonNode replied = expectOk(putJson("/api/admin/contact/" + firstMessage.path("id").asLong() + "/reply",
                admin.token(), Map.of("reply", "已收到，我们会尽快核实处理。")));
        assertThat(replied.path("status").asText()).isEqualTo("REPLIED");
        assertThat(replied.path("reply").asText()).isEqualTo("已收到，我们会尽快核实处理。");
        assertThat(replied.path("repliedBy").asLong()).isEqualTo(admin.userId());
        assertThat(replied.path("repliedByName").asText()).isEqualTo("测试-admin");
        assertThat(replied.path("repliedAt").asText()).isNotBlank();

        JsonNode publisherAfterReply = expectOk(getJson("/api/contact/my?orderId=" + orderId, publisher.token()));
        assertThat(publisherAfterReply.size()).isEqualTo(1);
        assertThat(publisherAfterReply.get(0).path("status").asText()).isEqualTo("REPLIED");
        assertThat(publisherAfterReply.get(0).path("reply").asText()).isEqualTo("已收到，我们会尽快核实处理。");
        JsonNode runnerAfterReply = expectOk(getJson("/api/contact/my?orderId=" + orderId, runner.token()));
        assertThat(runnerAfterReply.get(0).path("status").asText()).isEqualTo("PENDING");

        JsonNode repliedList = expectOk(getJson("/api/admin/contact/list?status=REPLIED&pageNum=1&pageSize=10",
                admin.token()));
        assertThat(repliedList.path("total").asLong()).isEqualTo(1);
        JsonNode pendingList = expectOk(getJson("/api/admin/contact/list?status=PENDING&pageNum=1&pageSize=10",
                admin.token()));
        assertThat(pendingList.path("total").asLong()).isEqualTo(1);
        expectError(getJson("/api/admin/contact/list?status=UNKNOWN", admin.token()), 400, "status 仅支持");
    }

    @Test
    @DisplayName("联系管理员消息按角色权限隔离：普通用户不能查看管理端，管理员不能以参与者身份提交留言")
    void contactEndpointsShouldEnforceRoles() throws Exception {
        Session user = login("student", "student123");
        Session admin = login("admin", "admin123");
        expectError(getJson("/api/admin/contact/list", user.token()), 403, "没有操作权限");
        expectError(postJson("/api/contact", admin.token(),
                Map.of("content", "管理员不需要向自己留言")), 403, "没有操作权限");
        expectError(getJson("/api/admin/contact/list", null), 401, "未登录或 token 缺失");
    }

    private JsonNode findByContent(JsonNode list, String content) {
        for (JsonNode item : list) {
            if (content.equals(item.path("content").asText())) {
                return item;
            }
        }
        return null;
    }
}
