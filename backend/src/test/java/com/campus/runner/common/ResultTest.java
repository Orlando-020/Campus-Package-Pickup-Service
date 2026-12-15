package com.campus.runner.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void successShouldCarryCodeMessageAndData() {
        List<String> data = List.of("a", "b");

        Result<List<String>> result = Result.success(data);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isEqualTo("操作成功");
        assertThat(result.getData()).containsExactly("a", "b");
    }

    @Test
    void successShouldAllowCustomMessage() {
        Result<Void> result = Result.success("发布成功", null);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isEqualTo("发布成功");
        assertThat(result.getData()).isNull();
    }

    @Test
    void errorShouldUseResultCode() {
        Result<Void> result = Result.error(ResultCode.NOT_FOUND);

        assertThat(result.getCode()).isEqualTo(404);
        assertThat(result.getMessage()).isEqualTo("资源不存在");
        assertThat(result.getData()).isNull();
    }

    @Test
    void errorShouldAllowCustomCodeAndMessage() {
        Result<Void> result = Result.error(409, "订单状态已变化，请刷新后重试");

        assertThat(result.getCode()).isEqualTo(409);
        assertThat(result.getMessage()).isEqualTo("订单状态已变化，请刷新后重试");
        assertThat(result.getData()).isNull();
    }

    @Test
    void serializedJsonShouldAlwaysContainCodeMessageAndData() throws Exception {
        String json = objectMapper.writeValueAsString(Result.error(ResultCode.UNAUTHORIZED));
        JsonNode node = objectMapper.readTree(json);

        assertThat(node.get("code").asInt()).isEqualTo(401);
        assertThat(node.get("message").asText()).isEqualTo("未登录或登录已过期");
        assertThat(node.has("data")).isTrue();
        assertThat(node.get("data").isNull()).isTrue();
    }
}
