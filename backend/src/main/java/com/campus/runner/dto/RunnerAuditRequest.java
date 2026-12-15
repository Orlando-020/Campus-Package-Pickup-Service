package com.campus.runner.dto;

import lombok.Data;

/**
 * 管理员审核跑腿员认证请求。
 */
@Data
public class RunnerAuditRequest {

    /**
     * true 表示审核通过，false 表示驳回。
     */
    private Boolean pass;
}
