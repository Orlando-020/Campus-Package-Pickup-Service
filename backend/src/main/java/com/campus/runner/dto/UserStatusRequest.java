package com.campus.runner.dto;

import lombok.Data;

/**
 * 管理员启用/禁用用户请求。
 */
@Data
public class UserStatusRequest {

    /**
     * 账号状态：1 启用、0 禁用。
     */
    private Integer status;
}
