package com.campus.runner.dto;

import lombok.Data;

/**
 * 取消订单请求。PENDING 状态可不传；ACCEPTED 状态取消时必须填写原因。
 */
@Data
public class CancelOrderRequest {

    /**
     * 取消说明/原因。
     */
    private String reason;
}
