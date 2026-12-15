package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

/**
 * 提交评价请求。兼容 order_id 与 orderId 两种字段名。
 */
@Data
public class ReviewCreateRequest {

    /**
     * 订单 ID。
     */
    @JsonAlias("order_id")
    private Long orderId;

    /**
     * 评分，1-5 星。
     */
    private Integer score;

    /**
     * 评价内容，可为空，最多 500 字。
     */
    private String content;
}
