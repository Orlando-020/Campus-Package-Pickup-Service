package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 发布方评价跑腿员请求。兼容 order_id 与 orderId 两种字段名；可选择匿名评价。
 */
@Data
@Schema(description = "发布方评价接单跑腿员的请求；兼容 order_id 与 orderId 两种字段名，可选择匿名评价")
public class ReviewCreateRequest {

    /**
     * 订单 ID。
     */
    @Schema(description = "订单 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("order_id")
    private Long orderId;

    /**
     * 评分，1-5 星。
     */
    @Schema(description = "评分，1～5 星：5 星 +2、4 星 +1、3 星 0、2 星 -1、1 星 -2",
            example = "5", minimum = "1", maximum = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer score;

    /**
     * 评价内容，可为空，最多 500 字。
     */
    @Schema(description = "评价内容，可为空，最多 500 字", example = "配送很快，服务很好")
    private String content;

    /**
     * 是否匿名评价，默认 false；true 时隐藏评价人身份，展示为“匿名用户”。
     */
    @Schema(description = "是否匿名评价，默认 false；true 时隐藏评价人 ID 与昵称，按“匿名用户”展示",
            example = "false", defaultValue = "false")
    @JsonAlias("is_anonymous")
    private Boolean anonymous;
}
