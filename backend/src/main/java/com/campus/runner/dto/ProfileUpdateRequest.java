package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 修改个人资料请求；只更新非 null 字段。
 */
@Data
@Schema(description = "修改个人资料请求；只更新非 null 字段")
public class ProfileUpdateRequest {

    /**
     * 昵称。
     */
    @Schema(description = "昵称", example = "同学A")
    private String nickname;

    /**
     * 手机号。
     */
    @Schema(description = "手机号", example = "13800000000")
    private String phone;

    /**
     * 头像地址。
     */
    @Schema(description = "头像图片 URL", example = "/uploads/avatar.png")
    private String avatar;
}
