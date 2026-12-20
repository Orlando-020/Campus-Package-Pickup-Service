package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 已登录用户修改密码请求。
 */
@Data
@Schema(description = "修改当前账号登录密码的请求；需先验证原密码，弱新密码仍会返回安全性提示")
public class ChangePasswordRequest {

    @Schema(description = "原登录密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("old_password")
    private String oldPassword;

    @Schema(description = "新登录密码；建议使用大小写字母、数字和特殊字符组合，长度至少 8 位",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("new_password")
    private String newPassword;
}
