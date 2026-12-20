package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理员调整订单状态的请求。
 */
@Data
@Schema(description = "管理员调整订单状态的请求；可指定任意有效订单状态")
public class AdminOrderStatusRequest {

    @Schema(description = "目标订单状态：PENDING、ACCEPTED、DELIVERING、DONE、REVIEWED、CANCELLED",
            example = "CANCELLED", requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {"PENDING", "ACCEPTED", "DELIVERING", "DONE", "REVIEWED", "CANCELLED"})
    private String status;
}
