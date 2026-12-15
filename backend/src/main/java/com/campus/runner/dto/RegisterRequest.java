package com.campus.runner.dto;

import lombok.Data;

/**
 * 用户注册请求。
 */
@Data
public class RegisterRequest {

    /**
     * 登录账号。
     */
    private String username;

    /**
     * 明文密码，服务端加密后保存。
     */
    private String password;

    /**
     * 昵称，可为空，默认使用用户名。
     */
    private String nickname;

    /**
     * 手机号，可为空。
     */
    private String phone;

    /**
     * 注册角色，仅允许 USER 或 RUNNER，缺省为 USER。
     */
    private String role;
}
