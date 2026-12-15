package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录成功返回结果：JWT 令牌与当前用户信息。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录成功返回结果：JWT 令牌与当前用户信息")
public class LoginVO {

    /**
     * JWT 令牌。
     */
    @Schema(description = "JWT 令牌，用于后续请求的 Authorization: Bearer <token>", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    /**
     * 令牌类型，固定为 Bearer。
     */
    @Schema(description = "令牌类型，固定为 Bearer", example = "Bearer")
    private String tokenType;

    /**
     * 当前用户信息。
     */
    @Schema(description = "当前用户信息")
    private UserVO user;
}
