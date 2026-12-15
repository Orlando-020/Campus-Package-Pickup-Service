package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.dto.LoginRequest;
import com.campus.runner.dto.ProfileUpdateRequest;
import com.campus.runner.dto.RegisterRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.UserService;
import com.campus.runner.vo.LoginVO;
import com.campus.runner.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户认证与资料接口，统一前缀 /api/user。
 *
 * <p>除 register、login 外均需登录；当前用户 ID 由 JwtInterceptor 校验 JWT 后写入 request attribute。
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户", description = "用户注册、登录、个人资料与跑腿员认证申请")
public class UserController {

    private final UserService userService;

    /**
     * 注册：role 仅允许 USER 或 RUNNER（缺省 USER），禁止注册 ADMIN。
     */
    @Operation(operationId = "userRegister", summary = "用户注册",
            description = "role 仅允许 USER 或 RUNNER（缺省 USER），禁止注册 ADMIN；注册成功后返回用户信息。")
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody RegisterRequest request) {
        return Result.ok(userService.register(request));
    }

    /**
     * 登录：校验用户名、密码与账号状态，返回 JWT 与用户信息。
     */
    @Operation(operationId = "userLogin", summary = "账号密码登录",
            description = "校验用户名、密码与账号状态，成功后返回 JWT 与用户信息。")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }

    /**
     * 查询当前登录用户信息。
     */
    @Operation(operationId = "getCurrentUser", summary = "查询当前登录用户信息",
            description = "根据请求头中的 Bearer Token 返回当前登录用户资料。")
    @SecurityRequirement(name = "BearerAuth")
    @GetMapping("/info")
    public Result<UserVO> info(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(userService.getCurrentUser(userId));
    }

    /**
     * 普通用户提交跑腿员认证申请，cert_status 置为 1（待审核）。
     * 角色校验由 JwtInterceptor 读取 @RequireRole 完成，Service 中再做一次业务兜底校验。
     */
    @Operation(operationId = "applyRunner", summary = "申请跑腿员认证",
            description = "仅 USER 角色可提交申请，提交后 cert_status 变为 1（待管理员审核）；用户须处于启用状态。")
    @SecurityRequirement(name = "BearerAuth")
    @PostMapping("/runner/apply")
    @RequireRole({"USER"})
    public Result<UserVO> applyRunner(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(userService.applyRunner(userId));
    }

    /**
     * 修改当前用户的昵称、手机号、头像。
     */
    @Operation(operationId = "updateProfile", summary = "修改个人资料",
            description = "只更新非 null 的 nickname、phone、avatar 字段。")
    @SecurityRequirement(name = "BearerAuth")
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestBody ProfileUpdateRequest request) {
        return Result.ok(userService.updateProfile(userId, request));
    }
}
