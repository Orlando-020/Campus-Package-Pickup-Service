package com.campus.runner.dto;

import lombok.Data;

/**
 * 用户登录请求。
 */
@Data
public class LoginRequest {

    /**
     * 登录账号。
     */
    private String username;

    /**
     * 明文密码。
     */
    private String password;
}
