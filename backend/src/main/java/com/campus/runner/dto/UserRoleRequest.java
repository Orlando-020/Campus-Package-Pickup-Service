package com.campus.runner.dto;

import lombok.Data;

/**
 * 管理员调整用户角色请求。
 */
@Data
public class UserRoleRequest {

    /**
     * 目标角色：USER、RUNNER 或 ADMIN。
     */
    private String role;
}
