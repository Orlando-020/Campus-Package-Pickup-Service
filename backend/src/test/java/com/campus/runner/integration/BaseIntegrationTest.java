package com.campus.runner.integration;

import com.campus.runner.service.SliderCaptchaService;
import com.campus.runner.util.JwtUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * MockMvc 集成测试基类。
 *
 * <p>测试使用 test profile 下的 H2（MySQL 兼容模式），无需外部 MySQL。
 * 每个测试方法执行前都会清理表并重新写入固定的测试用户、任务类型，
 * 保证测试相互独立；所有请求都通过 MockMvc 走完整的拦截器、Controller、Service 与 MyBatis 链路。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class BaseIntegrationTest {

    private static final DateTimeFormatter EXPECT_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Map<String, String> PASSWORD_HASH_CACHE = new ConcurrentHashMap<>();

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    protected BCryptPasswordEncoder passwordEncoder;

    @Autowired
    protected JwtUtil jwtUtil;

    @Autowired
    protected SliderCaptchaService sliderCaptchaService;

    @BeforeEach
    void resetDatabase() {
        sliderCaptchaService.clearForTests();
        jdbcTemplate.update("DELETE FROM contact_message");
        jdbcTemplate.update("DELETE FROM review");
        jdbcTemplate.update("DELETE FROM order_track");
        jdbcTemplate.update("DELETE FROM order_task");
        jdbcTemplate.update("DELETE FROM sys_user");
        jdbcTemplate.update("DELETE FROM task_type");

        seedTaskTypes();
        seedUser("admin", "admin123", "ADMIN", 0);
        seedUser("student", "student123", "USER", 0);
        seedUser("student2", "student123", "USER", 0);
        seedUser("runner01", "runner123", "RUNNER", 2);
        seedUser("runner02", "runner123", "RUNNER", 2);
    }

    private void seedTaskTypes() {
        jdbcTemplate.update("INSERT INTO task_type (id, name, icon, sort_order) VALUES (?, ?, ?, ?)",
                1L, "取快递", "express", 1);
        jdbcTemplate.update("INSERT INTO task_type (id, name, icon, sort_order) VALUES (?, ?, ?, ?)",
                2L, "代买", "shopping", 2);
        jdbcTemplate.update("INSERT INTO task_type (id, name, icon, sort_order) VALUES (?, ?, ?, ?)",
                3L, "代送文件", "document", 3);
    }

    private void seedUser(String username, String password, String role, int certStatus) {
        String encodedPassword = PASSWORD_HASH_CACHE.computeIfAbsent(password, passwordEncoder::encode);
        jdbcTemplate.update(
                "INSERT INTO sys_user (username, password, nickname, phone, role, cert_status, credit_score, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                username,
                encodedPassword,
                "测试-" + username,
                "13800000000",
                role,
                certStatus,
                100,
                1);
    }

    /**
     * 登录结果对象，包含用户 ID、token 和角色。
     */
    protected record Session(long userId, String token, String role) {
    }

    protected Session login(String username, String password) throws Exception {
        JsonNode data = expectOk(postJson("/api/user/login", null,
                Map.of("username", username, "password", password)));
        String token = data.path("token").asText();
        assertThat(token).isNotBlank();
        return new Session(
                data.path("user").path("id").asLong(),
                token,
                data.path("user").path("role").asText());
    }

    /**
     * 默认订单请求体：任务类型 1、赏金 15.50、期望时间为明天。
     */
    protected Map<String, Object> defaultOrderBody() {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("task_type_id", 1);
        request.put("reward", new BigDecimal("15.50"));
        request.put("pickup_addr", "菜鸟驿站A");
        request.put("delivery_addr", "1号宿舍楼");
        request.put("expect_time", futureExpectTime());
        request.put("remark", "取件码 1234");
        request.put("contact", "13800000000");
        return request;
    }

    /**
     * 以发布者身份发布一个默认订单：任务类型 1、赏金 15.50、期望时间为明天。
     */
    protected JsonNode publishDefaultOrder(String publisherToken) throws Exception {
        return expectOk(postJson("/api/order", publisherToken, defaultOrderBody()));
    }

    protected String futureExpectTime() {
        return LocalDateTime.now().plusDays(1).withNano(0).format(EXPECT_TIME_FORMATTER);
    }

    protected MvcResult getJson(String path, String token) throws Exception {
        MockHttpServletRequestBuilder builder = get(path).accept(MediaType.APPLICATION_JSON);
        addToken(builder, token);
        return mockMvc.perform(builder).andReturn();
    }

    /**
     * 获取一组有效滑动验证码，并把 captchaId 和正确滑块偏移量加入请求体。
     */
    protected Map<String, Object> withSliderCaptcha(Map<String, Object> body) throws Exception {
        JsonNode captcha = expectOk(getJson("/api/captcha/slider", null));
        String captchaId = captcha.path("captchaId").asText();
        Map<String, Object> request = new LinkedHashMap<>(body);
        request.put("captchaId", captchaId);
        request.put("captchaX", sliderCaptchaService.getTargetOffsetForTests(captchaId));
        return request;
    }

    protected MvcResult postJson(String path, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder builder = post(path).accept(MediaType.APPLICATION_JSON);
        addToken(builder, token);
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        return mockMvc.perform(builder).andReturn();
    }

    protected MvcResult putJson(String path, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder builder = put(path).accept(MediaType.APPLICATION_JSON);
        addToken(builder, token);
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        return mockMvc.perform(builder).andReturn();
    }

    protected MvcResult deleteJson(String path, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder builder = delete(path).accept(MediaType.APPLICATION_JSON);
        addToken(builder, token);
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        return mockMvc.perform(builder).andReturn();
    }

    private void addToken(MockHttpServletRequestBuilder builder, String token) {
        if (token != null) {
            builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
    }

    /**
     * 断言 HTTP 200 与统一响应 code=200，返回 data 节点。
     */
    protected JsonNode expectOk(MvcResult result) throws Exception {
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getResponse().getContentType()).contains(MediaType.APPLICATION_JSON_VALUE);
        JsonNode body = readBody(result);
        assertThat(body.path("code").asInt()).isEqualTo(200);
        assertThat(body.path("message").asText()).isNotBlank();
        assertThat(body.has("data")).isTrue();
        return body.get("data");
    }

    /**
     * 断言失败响应的 HTTP 状态码、统一响应 code、message，以及 data=null。
     */
    protected JsonNode expectError(MvcResult result, int expectedStatus, String expectedMessage) throws Exception {
        assertThat(result.getResponse().getStatus()).isEqualTo(expectedStatus);
        assertThat(result.getResponse().getContentType()).contains(MediaType.APPLICATION_JSON_VALUE);
        JsonNode body = readBody(result);
        assertThat(body.path("code").asInt()).isEqualTo(expectedStatus);
        assertThat(body.path("message").asText()).contains(expectedMessage);
        assertThat(body.has("data")).isTrue();
        assertThat(body.get("data").isNull()).isTrue();
        return body;
    }

    private JsonNode readBody(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(content).isNotBlank();
        return objectMapper.readTree(content);
    }

    protected String orderStatus(long orderId) {
        return jdbcTemplate.queryForObject(
                "SELECT status FROM order_task WHERE id = ?", String.class, orderId);
    }

    protected int creditScore(String username) {
        return jdbcTemplate.queryForObject(
                "SELECT credit_score FROM sys_user WHERE username = ?", Integer.class, username);
    }
}
