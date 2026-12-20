package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("OpenAPI 文档与 Knife4j 集成测试")
class OpenApiIntegrationTest extends BaseIntegrationTest {

    private static final Set<String> HTTP_METHODS =
            Set.of("get", "post", "put", "delete", "patch", "head", "options", "trace");

    private static final Set<String> PUBLIC_OPERATION_IDS =
            Set.of("userRegister", "userLogin", "getSliderCaptcha");

    private static final Set<String> EXPECTED_OPERATION_IDS = Set.of(
            "userRegister", "userLogin", "getCurrentUser", "applyRunner", "updateProfile", "changePassword",
            "deleteCurrentAccount", "getSliderCaptcha",
            "listTaskTypes", "uploadImage", "publishOrder", "listMyPublishedOrders", "cancelOrder",
            "confirmOrder", "listHallOrders", "grabOrder", "deliverOrder", "listMyTakenOrders",
            "getOrderDetail", "createReview", "listOrderReviews", "adminListUsers",
            "adminUpdateUserStatus", "adminUpdateUserRole", "adminListPendingRunners",
            "adminAuditRunner", "adminListOrders", "statsOverview", "statsTaskTypeDist",
            "statsDailyOrders", "statsRunnerRank", "createContactMessage", "listMyContactMessages",
            "adminListContactMessages", "adminReplyContactMessage", "adminUpdateOrderStatus");

    @Test
    @DisplayName("OpenAPI JSON 应包含全部接口、接口注解、统一响应模型和 JWT 安全方案")
    void openApiShouldDocumentAllApisWithMetadataAndJwtSecurity() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andReturn();
        JsonNode doc = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));

        assertThat(doc.path("openapi").asText()).startsWith("3.");
        assertThat(doc.path("info").path("title").asText()).isEqualTo("校园跑腿代取平台 API");
        assertThat(doc.path("paths").size()).isGreaterThan(0);

        Map<String, JsonNode> operations = collectOperations(doc);
        assertThat(operations).hasSize(36);
        assertThat(operations.keySet()).containsExactlyInAnyOrderElementsOf(EXPECTED_OPERATION_IDS);
        doc.path("paths").fieldNames().forEachRemaining(path -> {
            assertThat(path).startsWith("/api/");
            assertThat(path).doesNotEndWith("/");
        });

        for (Map.Entry<String, JsonNode> entry : operations.entrySet()) {
            JsonNode operation = entry.getValue();
            assertThat(operation.path("summary").asText()).as("%s 的 @Operation summary", entry.getKey()).isNotBlank();
            assertThat(operation.path("description").asText()).as("%s 的 @Operation description", entry.getKey()).isNotBlank();
            assertThat(operation.path("tags").isArray() && operation.path("tags").size() > 0)
                    .as("%s 的 @Tag", entry.getKey()).isTrue();
            if (PUBLIC_OPERATION_IDS.contains(entry.getKey())) {
                assertThat(operation.path("security").isMissingNode()).as("%s 不应要求认证", entry.getKey()).isTrue();
            } else {
                assertThat(hasBearerAuth(operation)).as("%s 应要求 BearerAuth", entry.getKey()).isTrue();
            }
            for (JsonNode parameter : operation.path("parameters")) {
                assertThat(parameter.path("name").asText()).as("内部请求属性不应出现在文档中").isNotEqualTo("userId");
            }
        }

        JsonNode securityScheme = doc.path("components").path("securitySchemes").path("BearerAuth");
        assertThat(securityScheme.path("type").asText()).isEqualTo("http");
        assertThat(securityScheme.path("scheme").asText()).isEqualTo("bearer");
        assertThat(securityScheme.path("bearerFormat").asText()).isEqualTo("JWT");

        JsonNode resultSchema = doc.path("components").path("schemas").path("ResultPageResultOrderListVO");
        assertThat(resultSchema.path("properties").has("code")).as("统一响应 code 字段").isTrue();
        assertThat(resultSchema.path("properties").has("message")).as("统一响应 message 字段").isTrue();
        assertThat(resultSchema.path("properties").has("data")).as("统一响应 data 字段").isTrue();

        JsonNode uploadFile = doc.path("paths").path("/api/upload/image").path("post")
                .path("requestBody").path("content").path("multipart/form-data")
                .path("schema").path("properties").path("file");
        assertThat(uploadFile.path("type").asText()).isEqualTo("string");
        assertThat(uploadFile.path("format").asText()).isEqualTo("binary");
    }

    @Test
    @DisplayName("Knife4j、Swagger UI 与 OpenAPI 配置端点应可在未登录时访问")
    void documentationUisShouldBeAccessibleWithoutToken() throws Exception {
        MvcResult knife4jPage = mockMvc.perform(get("/doc.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Knife4j")))
                .andReturn();

        String knife4jHtml = knife4jPage.getResponse().getContentAsString(StandardCharsets.UTF_8);
        Matcher asset = Pattern.compile("(?:\\./)?(webjars/knife4j/[^\"']+\\.js)").matcher(knife4jHtml);
        assertThat(asset.find()).as("Knife4j 页面应引用 WebJar 静态资源").isTrue();
        mockMvc.perform(get("/" + asset.group(1)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Swagger UI")));

        mockMvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }

    private Map<String, JsonNode> collectOperations(JsonNode doc) {
        Map<String, JsonNode> operations = new LinkedHashMap<>();
        for (Map.Entry<String, JsonNode> pathEntry : doc.path("paths").properties()) {
            for (Map.Entry<String, JsonNode> methodEntry : pathEntry.getValue().properties()) {
                if (HTTP_METHODS.contains(methodEntry.getKey())) {
                    operations.put(methodEntry.getValue().path("operationId").asText(), methodEntry.getValue());
                }
            }
        }
        return operations;
    }

    private boolean hasBearerAuth(JsonNode operation) {
        for (JsonNode requirement : operation.path("security")) {
            if (requirement.has("BearerAuth")) {
                return true;
            }
        }
        return false;
    }
}
