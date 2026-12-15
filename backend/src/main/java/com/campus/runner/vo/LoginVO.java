package com.campus.runner.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录成功返回结果：JWT 令牌与当前用户信息。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {

    /**
     * JWT 令牌。
     */
    private String token;

    /**
     * 令牌类型，固定为 Bearer。
     */
    private String tokenType;

    /**
     * 当前用户信息。
     */
    private UserVO user;
}
