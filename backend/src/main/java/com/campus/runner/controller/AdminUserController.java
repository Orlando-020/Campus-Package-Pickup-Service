package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.Result;
import com.campus.runner.dto.UserRoleRequest;
import com.campus.runner.dto.UserStatusRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.AdminUserService;
import com.campus.runner.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员用户管理接口，统一前缀 /api/admin/user，整类要求 ADMIN 角色。
 */
@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
@RequireRole({"ADMIN"})
@Tag(name = "管理员-用户", description = "管理员用户管理（需 ADMIN 角色）")
@SecurityRequirement(name = "BearerAuth")
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * 用户分页列表：支持 role 精确筛选、username 关键字模糊筛选。
     */
    @Operation(operationId = "adminListUsers", summary = "用户分页列表",
            description = "管理员分页查询用户，支持 role 精确筛选和 username 关键字模糊筛选；需 ADMIN 角色。")
    @GetMapping("/list")
    public Result<PageResult<UserVO>> list(
            @Parameter(description = "角色筛选：USER、RUNNER、ADMIN；不传表示全部",
                    schema = @Schema(allowableValues = {"USER", "RUNNER", "ADMIN"}))
            @RequestParam(value = "role", required = false) String role,
            @Parameter(description = "用户名关键字，模糊匹配")
            @RequestParam(value = "username", required = false) String username,
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数，最大 100", example = "10")
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(adminUserService.listUsers(role, username, pageNum, pageSize));
    }

    /**
     * 启用或禁用用户；管理员不能禁用自己的账号。
     */
    @Operation(operationId = "adminUpdateUserStatus", summary = "启用/禁用用户",
            description = "管理员将指定用户 status 设为 1（启用）或 0（禁用）；管理员不能禁用自己的账号。")
    @PutMapping("/{id}/status")
    public Result<UserVO> updateStatus(
                @Parameter(description = "目标用户 ID", required = true, example = "2")
                @PathVariable("id") Long id,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long adminId,
                @RequestBody UserStatusRequest request) {
        Integer status = request == null ? null : request.getStatus();
        return Result.ok(adminUserService.updateStatus(adminId, id, status));
    }

    /**
     * 调整用户角色（USER / RUNNER / ADMIN），同步维护跑腿员认证状态。
     */
    @Operation(operationId = "adminUpdateUserRole", summary = "调整用户角色",
            description = "管理员调整用户角色（USER/RUNNER/ADMIN），同步维护跑腿员认证状态；管理员不能降级自己。")
    @PutMapping("/{id}/role")
    public Result<UserVO> updateRole(
                @Parameter(description = "目标用户 ID", required = true, example = "2")
                @PathVariable("id") Long id,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long adminId,
                @RequestBody UserRoleRequest request) {
        String role = request == null ? null : request.getRole();
        return Result.ok(adminUserService.updateRole(adminId, id, role));
    }
}
