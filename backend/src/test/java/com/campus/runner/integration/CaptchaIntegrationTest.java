package com.campus.runner.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("图像滑动验证码 MockMvc 集成测试")
class CaptchaIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("滑动验证码接口公开返回图片与参数，不泄露目标位置")
    void sliderCaptchaShouldBePublicAndNotExposeTarget() throws Exception {
        JsonNode captcha = expectOk(getJson("/api/captcha/slider", null));
        assertThat(captcha.path("captchaId").asText()).isNotBlank();
        assertThat(captcha.path("backgroundImage").asText()).startsWith("data:image/png;base64,");
        assertThat(captcha.path("puzzleImage").asText()).startsWith("data:image/png;base64,");
        byte[] background = Base64.getDecoder().decode(
                captcha.path("backgroundImage").asText().substring("data:image/png;base64,".length()));
        assertThat(background.length).isGreaterThan(100);
        assertThat(captcha.path("canvasWidth").asInt()).isEqualTo(320);
        assertThat(captcha.path("canvasHeight").asInt()).isEqualTo(160);
        assertThat(captcha.path("puzzleWidth").asInt()).isEqualTo(52);
        assertThat(captcha.path("puzzleHeight").asInt()).isEqualTo(52);
        assertThat(captcha.path("maxOffset").asInt())
                .isEqualTo(captcha.path("canvasWidth").asInt() - captcha.path("puzzleWidth").asInt());
        assertThat(captcha.path("expiresInSeconds").asInt()).isEqualTo(120);
        assertThat(captcha.has("targetX")).isFalse();
        assertThat(captcha.has("targetOffset")).isFalse();
    }

    @Test
    @DisplayName("注册必须通过一次性滑动验证，错误验证码不可重试")
    void registerShouldRequireOneTimeValidSliderCaptcha() throws Exception {
        Map<String, Object> base = new LinkedHashMap<>();
        base.put("username", "captcha_user");
        base.put("password", "Strong#Pass123");

        expectError(postJson("/api/user/register", null, base), 400, "请先完成滑动验证");

        JsonNode first = expectOk(getJson("/api/captcha/slider", null));
        String firstId = first.path("captchaId").asText();
        int target = sliderCaptchaService.getTargetOffsetForTests(firstId);

        Map<String, Object> wrong = new LinkedHashMap<>(base);
        wrong.put("captchaId", firstId);
        wrong.put("captchaX", target + 50);
        expectError(postJson("/api/user/register", null, wrong), 400, "滑动验证失败，请重试");

        // 错误尝试已经消费该验证码；即使改回正确偏移也不能再次使用
        Map<String, Object> retrySame = new LinkedHashMap<>(base);
        retrySame.put("captchaId", firstId);
        retrySame.put("captchaX", target);
        expectError(postJson("/api/user/register", null, retrySame), 400, "滑动验证已失效，请刷新后重试");

        JsonNode second = expectOk(getJson("/api/captcha/slider", null));
        String secondId = second.path("captchaId").asText();
        Map<String, Object> valid = new LinkedHashMap<>(base);
        valid.put("captchaId", secondId);
        valid.put("captchaX", sliderCaptchaService.getTargetOffsetForTests(secondId));
        JsonNode registered = expectOk(postJson("/api/user/register", null, valid));
        assertThat(registered.path("username").asText()).isEqualTo("captcha_user");
        assertThat(registered.path("passwordSecurity").path("weak").asBoolean()).isFalse();

        expectError(postJson("/api/user/register", null, valid), 400, "滑动验证已失效，请刷新后重试");
    }
}
