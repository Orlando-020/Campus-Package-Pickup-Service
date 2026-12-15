package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户登录请求。
 */
@Data
@Schema(description = "用户登录请求")
public class LoginRequest {

    /**
     * 登录账号。
     */
    @Schema(description = "登录账号", example = "student", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /**
     * 明文密码。
     */
    @Schema(description = "明文密码", example = "student123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
