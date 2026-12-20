package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonAlias;

/**
 * 用户注册请求。
 */
@Data
@Schema(description = "用户注册请求")
public class RegisterRequest {

    /**
     * 登录账号。
     */
    @Schema(description = "登录账号，需全局唯一", example = "student_new", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /**
     * 明文密码，服务端加密后保存。
     */
    @Schema(description = "明文密码，服务端会使用 BCrypt 加密后保存", example = "student123",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    /**
     * 昵称，可为空，默认使用用户名。
     */
    @Schema(description = "昵称，可为空，默认使用用户名", example = "新同学")
    private String nickname;

    /**
     * 手机号，普通用户可为空；注册 RUNNER 时必填。
     */
    @Schema(description = "手机号：普通用户可为空；注册 RUNNER 时必填", example = "13800000000")
    private String phone;

    /**
     * 注册角色，仅允许 USER 或 RUNNER，缺省为 USER。
     */
    @Schema(description = "注册角色，仅允许 USER 或 RUNNER，缺省为 USER", example = "USER",
            allowableValues = {"USER", "RUNNER"})
    private String role;

    /**
     * 图像滑动验证码 ID。
     */
    @Schema(description = "滑动验证码 ID，由 GET /api/captcha/slider 返回",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("captcha_id")
    private String captchaId;

    /**
     * 滑块横向偏移量，需与拼图缺口位置对齐。
     */
    @Schema(description = "滑块横向偏移量（像素），需与拼图缺口位置对齐", example = "142",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("captcha_x")
    private Integer captchaX;
}
