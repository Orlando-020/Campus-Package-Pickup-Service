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

    /**
     * 是否已注销：0-正常，1-已注销（账号已完成匿名化处理）。
     */
    private Integer deleted;

    /**
     * 账号注销时间；未注销时为 null。
     */
    private LocalDateTime deletedAt;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
