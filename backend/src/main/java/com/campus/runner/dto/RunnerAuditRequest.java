package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理员审核跑腿员认证请求。
 */
@Data
@Schema(description = "管理员审核跑腿员认证请求")
public class RunnerAuditRequest {

    /**
     * true 表示审核通过，false 表示驳回。
     */
    @Schema(description = "true 表示审核通过，false 表示驳回", example = "true",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean pass;
}
