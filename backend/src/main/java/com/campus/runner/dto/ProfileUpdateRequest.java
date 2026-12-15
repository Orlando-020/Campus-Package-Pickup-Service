package com.campus.runner.dto;

import lombok.Data;

/**
 * 修改个人资料请求；只更新非 null 字段。
 */
@Data
public class ProfileUpdateRequest {

    /**
     * 昵称。
     */
    private String nickname;

    /**
     * 手机号。
     */
    private String phone;

    /**
     * 头像地址。
     */
    private String avatar;
}
