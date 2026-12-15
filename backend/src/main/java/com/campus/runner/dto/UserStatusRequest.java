package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理员启用/禁用用户请求。
 */
@Data
@Schema(description = "管理员启用/禁用用户请求")
public class UserStatusRequest {

    /**
     * 账号状态：1 启用、0 禁用。
     */
    @Schema(description = "账号状态：1 启用、0 禁用", example = "1", allowableValues = {"0", "1"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;
}
