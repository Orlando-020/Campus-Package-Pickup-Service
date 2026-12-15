package com.campus.runner.interceptor;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.common.ResultCode;
import com.campus.runner.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * JWT 登录拦截器与角色权限校验。
 *
 * <p>处理顺序：
 * <ol>
 *     <li>CORS 预检（OPTIONS）直接放行；</li>
 *     <li>从 {@code Authorization: Bearer <token>} 读取并校验 JWT，失败返回 401 与统一 Result；</li>
 *     <li>校验成功后将 userId、role 写入 request attribute；</li>
 *     <li>读取 Controller 方法或类上的 {@link RequireRole}，当前角色不在允许列表时返回 403。</li>
 * </ol>
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * 当前登录用户 ID 的 request attribute 名称。
     */
    public static final String ATTR_USER_ID = "userId";

    /**
     * 当前登录用户角色的 request attribute 名称。
     */
    public static final String ATTR_ROLE = "role";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // CORS 预检请求不会携带 Authorization，必须直接放行，否则跨域请求无法通过预检
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(BEARER_PREFIX)) {
            return writeError(response, HttpStatus.UNAUTHORIZED, "未登录或 token 缺失");
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (!StringUtils.hasText(token)) {
            return writeError(response, HttpStatus.UNAUTHORIZED, "未登录或 token 缺失");
        }

        Long userId;
        String role;
        try {
            Claims claims = jwtUtil.parseToken(token);
            userId = jwtUtil.getUserId(claims);
            role = jwtUtil.getRole(claims);
        } catch (ExpiredJwtException exception) {
            return writeError(response, HttpStatus.UNAUTHORIZED, "登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException exception) {
            return writeError(response, HttpStatus.UNAUTHORIZED, "无效的 token");
        }
        if (userId == null || !StringUtils.hasText(role)) {
            return writeError(response, HttpStatus.UNAUTHORIZED, "无效的 token");
        }

        request.setAttribute(ATTR_USER_ID, userId);
        request.setAttribute(ATTR_ROLE, role);

        if (handler instanceof HandlerMethod handlerMethod) {
            RequireRole requireRole = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), RequireRole.class);
            if (requireRole == null) {
                requireRole = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), RequireRole.class);
            }
            if (requireRole != null && !Arrays.asList(requireRole.value()).contains(role)) {
                return writeError(response, HttpStatus.FORBIDDEN, ResultCode.FORBIDDEN.getMessage());
            }
        }
        return true;
    }

    /**
     * 输出统一 Result 格式的错误响应，并设置对应的 HTTP 状态码。
     */
    private boolean writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.fail(status.value(), message));
        return false;
    }
}
