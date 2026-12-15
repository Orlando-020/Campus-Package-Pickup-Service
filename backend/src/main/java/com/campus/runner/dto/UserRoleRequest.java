package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理员调整用户角色请求。
 */
@Data
@Schema(description = "管理员调整用户角色请求")
public class UserRoleRequest {

    /**
     * 目标角色：USER、RUNNER 或 ADMIN。
     */
    @Schema(description = "目标角色", example = "RUNNER", allowableValues = {"USER", "RUNNER", "ADMIN"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String role;
}
