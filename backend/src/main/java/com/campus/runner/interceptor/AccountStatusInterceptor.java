package com.campus.runner.interceptor;

import com.campus.runner.common.Result;
import com.campus.runner.entity.SysUser;
import com.campus.runner.mapper.SysUserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 登录账号实时状态校验。
 *
 * <p>在 JWT 签名校验之后查询数据库，确保已注销、被禁用或不存在的账号即使持有有效期内旧 token
 * 也不能继续访问受保护接口。账号注销后旧 token 会得到 401，被禁用账号会得到 403，
 * 响应仍为统一 {@code Result{code,message,data}} 格式。
 */
@Component
@RequiredArgsConstructor
public class AccountStatusInterceptor implements HandlerInterceptor {

    private static final int STATUS_NORMAL = 1;

    private final SysUserMapper sysUserMapper;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Object attribute = request.getAttribute(JwtInterceptor.ATTR_USER_ID);
        if (!(attribute instanceof Long userId)) {
            return true;
        }
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || Integer.valueOf(1).equals(user.getDeleted())) {
            return writeError(response, HttpStatus.UNAUTHORIZED, "账号已注销，请重新登录");
        }
        if (!Integer.valueOf(STATUS_NORMAL).equals(user.getStatus())) {
            return writeError(response, HttpStatus.FORBIDDEN, "账号已被禁用");
        }
        return true;
    }

    private boolean writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.fail(status.value(), message));
        return false;
    }
}
