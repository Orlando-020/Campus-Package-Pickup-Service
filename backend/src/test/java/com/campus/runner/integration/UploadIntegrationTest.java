package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

@DisplayName("图片上传与订单凭证 MockMvc 集成测试")
class UploadIntegrationTest extends BaseIntegrationTest {

    private static final byte[] ONE_PIXEL_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=");

    @Test
    @DisplayName("登录用户上传 PNG 后返回可访问 URL，且静态资源可读取")
    void uploadImageShouldStoreFileAndReturnAccessibleUrl() throws Exception {
        Session student = login("student", "student123");

        JsonNode data = upload(student.token(), pngFile("waybill.png"));
        String url = data.path("url").asText();
        assertThat(url).matches("/uploads/[a-f0-9]{32}\\.png");
        assertThat(data.path("fullUrl").asText()).contains(url);
        assertThat(data.path("contentType").asText()).isEqualTo("image/png");
        assertThat(data.path("size").asLong()).isEqualTo(ONE_PIXEL_PNG.length);
        assertThat(data.path("originalName").asText()).isEqualTo("waybill.png");

        MvcResult fileResult = mockMvc.perform(get(url)).andReturn();
        assertThat(fileResult.getResponse().getStatus()).isEqualTo(200);
        assertThat(fileResult.getResponse().getContentAsByteArray()).isEqualTo(ONE_PIXEL_PNG);
    }

    @Test
    @DisplayName("未携带 token 上传图片返回 401")
    void uploadWithoutTokenShouldReturnUnauthorized() throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/upload/image").file(pngFile("waybill.png")))
                .andReturn();
        expectError(result, 401, "未登录或 token 缺失");
    }

    @Test
    @DisplayName("非图片文件和缺失 file 字段均返回 400")
    void invalidMultipartShouldReturnBadRequest() throws Exception {
        Session student = login("student", "student123");
        MockMultipartFile textFile = new MockMultipartFile(
                "file", "note.txt", "text/plain", "not an image".getBytes(StandardCharsets.UTF_8));
        MvcResult invalidType = mockMvc.perform(
                        multipart("/api/upload/image")
                                .file(textFile)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + student.token()))
                .andReturn();
        expectError(invalidType, 400, "仅支持 JPG、PNG、GIF、WebP 格式的图片");

        MvcResult missingFile = mockMvc.perform(
                        multipart("/api/upload/image")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + student.token()))
                .andReturn();
        expectError(missingFile, 400, "请选择要上传的图片");
    }

    @Test
    @DisplayName("发单携带快递单照片、配送携带送达照片，订单详情返回两个照片 URL")
    void publishAndDeliverShouldSupportPhotos() throws Exception {
        Session publisher = login("student", "student123");
        Session runner = login("runner01", "runner123");

        String waybillPhoto = upload(publisher.token(), pngFile("waybill.png")).path("url").asText();
        Map<String, Object> orderBody = defaultOrderBody();
        orderBody.put("waybill_photo", waybillPhoto);
        JsonNode order = expectOk(postJson("/api/order", publisher.token(), orderBody));
        long orderId = order.path("id").asLong();
        assertThat(order.path("waybillPhoto").asText()).isEqualTo(waybillPhoto);

        expectOk(putJson("/api/order/" + orderId + "/grab", runner.token(), null));
        String deliveryPhoto = upload(runner.token(), pngFile("delivery.png")).path("url").asText();
        JsonNode delivered = expectOk(putJson("/api/order/" + orderId + "/deliver", runner.token(),
                Map.of("delivery_photo", deliveryPhoto)));
        assertThat(delivered.path("deliveryPhoto").asText()).isEqualTo(deliveryPhoto);

        JsonNode detail = expectOk(getJson("/api/order/" + orderId, publisher.token()));
        assertThat(detail.path("waybillPhoto").asText()).isEqualTo(waybillPhoto);
        assertThat(detail.path("deliveryPhoto").asText()).isEqualTo(deliveryPhoto);
    }

    private JsonNode upload(String token, MockMultipartFile file) throws Exception {
        MvcResult result = mockMvc.perform(
                        multipart("/api/upload/image")
                                .file(file)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andReturn();
        return expectOk(result);
    }

    private MockMultipartFile pngFile(String fileName) {
        return new MockMultipartFile("file", fileName, "image/png", ONE_PIXEL_PNG);
    }
}
