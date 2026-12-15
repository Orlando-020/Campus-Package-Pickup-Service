package com.campus.runner.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void okShouldCarryCodeMessageAndData() {
        List<String> data = List.of("a", "b");

        Result<List<String>> result = Result.ok(data);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isEqualTo("操作成功");
        assertThat(result.getData()).containsExactly("a", "b");
    }

    @Test
    void okShouldAllowNoDataAndCustomMessage() {
        Result<Void> empty = Result.ok();
        Result<Void> custom = Result.ok("发布成功", null);

        assertThat(empty.getCode()).isEqualTo(200);
        assertThat(empty.getMessage()).isEqualTo("操作成功");
        assertThat(empty.getData()).isNull();
        assertThat(custom.getCode()).isEqualTo(200);
        assertThat(custom.getMessage()).isEqualTo("发布成功");
        assertThat(custom.getData()).isNull();
    }

    @Test
    void failShouldUseDefaultInternalError() {
        Result<Void> result = Result.fail();

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMessage()).isEqualTo("服务器内部错误");
        assertThat(result.getData()).isNull();
    }

    @Test
    void failShouldAllowCustomMessageWithDefaultCode() {
        Result<Void> result = Result.fail("操作失败，请稍后重试");

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMessage()).isEqualTo("操作失败，请稍后重试");
        assertThat(result.getData()).isNull();
    }

    @Test
    void failShouldUseResultCode() {
        Result<Void> result = Result.fail(ResultCode.NOT_FOUND);

        assertThat(result.getCode()).isEqualTo(404);
        assertThat(result.getMessage()).isEqualTo("资源不存在");
        assertThat(result.getData()).isNull();
    }

    @Test
    void failShouldAllowCustomCodeAndMessage() {
        Result<Void> result = Result.fail(ResultCode.CONFLICT, "订单状态已变化，请刷新后重试");

        assertThat(result.getCode()).isEqualTo(409);
        assertThat(result.getMessage()).isEqualTo("订单状态已变化，请刷新后重试");
        assertThat(result.getData()).isNull();
    }

    @Test
    void serializedJsonShouldAlwaysContainCodeMessageAndData() throws Exception {
        String json = objectMapper.writeValueAsString(Result.fail(ResultCode.UNAUTHORIZED));
        JsonNode node = objectMapper.readTree(json);

        assertThat(node.get("code").asInt()).isEqualTo(401);
        assertThat(node.get("message").asText()).isEqualTo("未登录或登录已过期");
        assertThat(node.has("data")).isTrue();
        assertThat(node.get("data").isNull()).isTrue();
    }
}
