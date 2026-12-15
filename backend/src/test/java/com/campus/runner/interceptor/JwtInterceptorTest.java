package com.campus.runner.interceptor;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.GlobalExceptionHandler;
import com.campus.runner.common.Result;
import com.campus.runner.util.JwtUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JwtInterceptorTest {

    private static final String SECRET = "unit-test-secret-key-for-jwt-interceptor-0123456789-abcdef";
    private static final long EXPIRE_MILLIS = 3_600_000L;

    private final JwtUtil jwtUtil = new JwtUtil(SECRET, EXPIRE_MILLIS);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        JwtInterceptor interceptor = new JwtInterceptor(jwtUtil, objectMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(new ApiController(), new AdminController())
                .addInterceptors(interceptor)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void missingTokenShouldReturn401Result() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/test/info"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(body.get("code").asInt()).isEqualTo(401);
        assertThat(body.get("message").asText()).isEqualTo("未登录或 token 缺失");
        assertThat(body.has("data")).isTrue();
        assertThat(body.get("data").isNull()).isTrue();
    }

    @Test
    void invalidAndExpiredTokensShouldReturn401Result() throws Exception {
        mockMvc.perform(get("/api/test/info").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("无效的 token"));

        String expiredToken = new JwtUtil(SECRET, -1_000L).generateToken(2L, "USER");
        mockMvc.perform(get("/api/test/info").header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("登录已过期，请重新登录"));
    }

    @Test
    void validTokenShouldExposeUserIdAndRoleAsRequestAttributes() throws Exception {
        String token = jwtUtil.generateToken(2L, "USER");

        mockMvc.perform(get("/api/test/info").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.userId").value(2))
                .andExpect(jsonPath("$.data.role").value("USER"));
    }

    @Test
    void requireRoleOnMethodShouldRejectWrongRoleAndAllowMatchingRole() throws Exception {
        String userToken = jwtUtil.generateToken(2L, "USER");
        String adminToken = jwtUtil.generateToken(1L, "ADMIN");

        mockMvc.perform(get("/api/test/admin-only").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("没有操作权限"));
        mockMvc.perform(get("/api/test/admin-only").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("admin-ok"));
        mockMvc.perform(get("/api/test/user-only").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
        mockMvc.perform(get("/api/test/user-only").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("user-ok"));
    }

    @Test
    void requireRoleOnControllerClassShouldBeHonored() throws Exception {
        mockMvc.perform(get("/api/test/class-admin").header("Authorization",
                        "Bearer " + jwtUtil.generateToken(2L, "USER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
        mockMvc.perform(get("/api/test/class-admin").header("Authorization",
                        "Bearer " + jwtUtil.generateToken(1L, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("class-admin-ok"));
    }

    @Test
    void optionsRequestShouldPassWithoutToken() throws Exception {
        mockMvc.perform(options("/api/test/info"))
                .andExpect(status().isOk());
    }

    @RestController
    static class ApiController {

        @GetMapping("/api/test/info")
        public Result<Map<String, Object>> info(
                @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestAttribute(JwtInterceptor.ATTR_ROLE) String role) {
            return Result.ok(Map.of("userId", userId, "role", role));
        }

        @GetMapping("/api/test/user-only")
        @RequireRole({"USER"})
        public Result<String> userOnly() {
            return Result.ok("user-ok");
        }

        @GetMapping("/api/test/admin-only")
        @RequireRole({"ADMIN"})
        public Result<String> adminOnly() {
            return Result.ok("admin-ok");
        }
    }

    @RestController
    @RequireRole({"ADMIN"})
    static class AdminController {

        @GetMapping("/api/test/class-admin")
        public Result<String> classAdmin() {
            return Result.ok("class-admin-ok");
        }
    }
}
