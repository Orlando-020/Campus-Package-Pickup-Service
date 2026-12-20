package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 注销当前账户请求：需要登录密码和滑块验证。
 */
@Data
@Schema(description = "注销当前账户请求：必须同时验证登录密码和图像滑动验证码")
public class AccountDeleteRequest {

    @Schema(description = "当前账号的登录密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "滑动验证码 ID，由 GET /api/captcha/slider 返回", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("captcha_id")
    private String captchaId;

    @Schema(description = "滑块横向偏移量（像素），需与拼图缺口位置对齐", example = "142",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("captcha_x")
    private Integer captchaX;
}
