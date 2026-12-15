package com.campus.runner.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应数据库表 sys_user。
 */
@Data
public class SysUser {

    private Long id;

    private String username;

    private String password;

    private String nickname;

    private String phone;

    private String avatar;

    private String role;

    private Integer certStatus;

    private Integer creditScore;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
