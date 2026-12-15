package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.Result;
import com.campus.runner.dto.UserRoleRequest;
import com.campus.runner.dto.UserStatusRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.AdminUserService;
import com.campus.runner.vo.UserVO;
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
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * 用户分页列表：支持 role 精确筛选、username 关键字模糊筛选。
     */
    @GetMapping("/list")
    public Result<PageResult<UserVO>> list(
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(adminUserService.listUsers(role, username, pageNum, pageSize));
    }

    /**
     * 启用或禁用用户；管理员不能禁用自己的账号。
     */
    @PutMapping("/{id}/status")
    public Result<UserVO> updateStatus(@PathVariable("id") Long id,
                                       @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long adminId,
                                       @RequestBody UserStatusRequest request) {
        Integer status = request == null ? null : request.getStatus();
        return Result.ok(adminUserService.updateStatus(adminId, id, status));
    }

    /**
     * 调整用户角色（USER / RUNNER / ADMIN），同步维护跑腿员认证状态。
     */
    @PutMapping("/{id}/role")
    public Result<UserVO> updateRole(@PathVariable("id") Long id,
                                     @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long adminId,
                                     @RequestBody UserRoleRequest request) {
        String role = request == null ? null : request.getRole();
        return Result.ok(adminUserService.updateRole(adminId, id, role));
    }
}
