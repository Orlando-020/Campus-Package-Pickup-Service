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
public class UserController {

    private final UserService userService;

    /**
     * 注册：role 仅允许 USER 或 RUNNER（缺省 USER），禁止注册 ADMIN。
     */
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody RegisterRequest request) {
        return Result.ok(userService.register(request));
    }

    /**
     * 登录：校验用户名、密码与账号状态，返回 JWT 与用户信息。
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }

    /**
     * 查询当前登录用户信息。
     */
    @GetMapping("/info")
    public Result<UserVO> info(@RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(userService.getCurrentUser(userId));
    }

    /**
     * 普通用户提交跑腿员认证申请，cert_status 置为 1（待审核）。
     * 角色校验由 JwtInterceptor 读取 @RequireRole 完成，Service 中再做一次业务兜底校验。
     */
    @PostMapping("/runner/apply")
    @RequireRole({"USER"})
    public Result<UserVO> applyRunner(@RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(userService.applyRunner(userId));
    }

    /**
     * 修改当前用户的昵称、手机号、头像。
     */
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                                        @RequestBody ProfileUpdateRequest request) {
        return Result.ok(userService.updateProfile(userId, request));
    }
}
