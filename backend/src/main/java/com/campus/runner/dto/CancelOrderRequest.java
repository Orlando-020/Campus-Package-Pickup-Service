package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 取消订单请求。PENDING 状态可不传；ACCEPTED 状态取消时必须填写原因。
 */
@Data
@Schema(description = "取消订单请求；PENDING 可不传原因，ACCEPTED 必须填写 reason")
public class CancelOrderRequest {

    /**
     * 取消说明/原因。
     */
    @Schema(description = "取消说明/原因；ACCEPTED 订单取消时必填，最多 200 字", example = "临时有事")
    private String reason;
}
