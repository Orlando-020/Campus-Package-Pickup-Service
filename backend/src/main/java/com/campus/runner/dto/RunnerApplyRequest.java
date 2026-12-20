package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 普通用户申请成为跑腿员的请求。
 */
@Data
@Schema(description = "普通用户申请成为跑腿员的请求；申请时必须有联系电话")
public class RunnerApplyRequest {

    /**
     * 联系电话；若用户资料中已有电话，可不重复提交。
     */
    @Schema(description = "联系电话；用户资料中已有电话时可省略，否则申请必须提供", example = "13800000000")
    private String phone;
}
