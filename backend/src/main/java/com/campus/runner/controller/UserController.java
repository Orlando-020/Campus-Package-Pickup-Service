package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.dto.AccountDeleteRequest;
import com.campus.runner.dto.ChangePasswordRequest;
import com.campus.runner.dto.LoginRequest;
import com.campus.runner.dto.ProfileUpdateRequest;
import com.campus.runner.dto.RegisterRequest;
import com.campus.runner.dto.RunnerApplyRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.UserService;
import com.campus.runner.vo.LoginVO;
import com.campus.runner.vo.PasswordSecurityVO;
import com.campus.runner.vo.RegisterVO;
import com.campus.runner.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@Tag(name = "用户", description = "用户注册、登录、个人资料、密码修改与账户注销")
public class UserController {

    private final UserService userService;

    /**
     * 注册：需通过图像滑动验证；role 仅允许 USER 或 RUNNER（缺省 USER），禁止注册 ADMIN。
     */
    @Operation(operationId = "userRegister", summary = "用户注册",
            description = "需先通过 GET /api/captcha/slider 获取图像滑动验证码，并在请求体回传 captchaId 与 captchaX。"
                    + "role 仅允许 USER 或 RUNNER（缺省 USER），禁止注册 ADMIN；用户名全局唯一，密码允许重复。"
                    + "密码较弱时注册仍成功，但 Result.message 与 data.passwordSecurity 会提示尽快修改密码，"
                    + "建议使用大小写字母、数字和特殊字符组合且长度至少 8 位。")
    @PostMapping("/register")
    public Result<RegisterVO> register(@RequestBody RegisterRequest request) {
        RegisterVO result = userService.register(request);
        PasswordSecurityVO security = result.getPasswordSecurity();
        if (security != null && security.isWeak()) {
            return Result.ok("注册成功，但" + security.getMessage(), result);
        }
        return Result.ok(result);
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
            description = "仅 USER 角色可提交申请，提交后 cert_status 变为 1（待管理员审核）；用户须处于启用状态。"
                    + "申请必须提供联系电话：可提交 phone，或使用资料中已有的电话；未提供电话返回 400。"
                    + "管理员可通过 PUT /api/admin/runner/{id}/cert 传入 pass=false 驳回申请。")
    @SecurityRequirement(name = "BearerAuth")
    @PostMapping("/runner/apply")
    @RequireRole({"USER"})
    public Result<UserVO> applyRunner(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @RequestBody(required = false) RunnerApplyRequest request) {
        return Result.ok(userService.applyRunner(userId, request));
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

    /**
     * 修改当前账号的登录密码。
     */
    @Operation(operationId = "changePassword", summary = "修改登录密码",
            description = "校验原密码后更新登录密码并返回新密码的安全性评估；弱新密码仍会成功修改，"
                    + "但 Result.message 与 data 会提示修改为包含大小写字母、数字和特殊字符且长度至少 8 位的密码。")
    @SecurityRequirement(name = "BearerAuth")
    @PutMapping("/password")
    public Result<PasswordSecurityVO> changePassword(
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestBody ChangePasswordRequest request) {
        PasswordSecurityVO security = userService.changePassword(userId, request);
        if (security.isWeak()) {
            return Result.ok("密码已修改，但" + security.getMessage(), security);
        }
        return Result.ok(security);
    }

    /**
     * 注销当前账号：需要登录密码和滑块验证码，并检查是否存在进行中的订单。
     */
    @Operation(operationId = "deleteCurrentAccount", summary = "注销当前账户",
            description = "校验登录密码和图像滑动验证码后注销当前账号；管理员账号不支持自助注销；"
                    + "存在进行中订单（PENDING/ACCEPTED/DELIVERING）返回 409。"
                    + "注销会物理删除该账户及其历史订单、评价、轨迹和联系消息，旧 JWT 立即失效，原用户名可重新注册。")
    @SecurityRequirement(name = "BearerAuth")
    @DeleteMapping("/account")
    public Result<Void> deleteAccount(
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestBody AccountDeleteRequest request) {
        userService.deleteAccount(userId, request);
        return Result.ok("账户已注销", (Void) null);
    }
}
