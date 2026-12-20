package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 发布方或接单方联系管理员的留言请求。
 */
@Data
@Schema(description = "发布方或接单方联系管理员的留言请求；可关联当前用户参与的订单")
public class ContactMessageCreateRequest {

    /**
     * 关联订单 ID，可为空；不为空时当前用户必须是该订单的发布方或接单跑腿员。
     */
    @Schema(description = "关联订单 ID，可为空；不为空时必须为当前用户参与的订单", example = "1")
    @JsonAlias("order_id")
    private Long orderId;

    /**
     * 留言内容，不能为空，最多 500 字。
     */
    @Schema(description = "留言内容，不能为空，最多 500 字", example = "您好，这个订单联系不上对方，请协助处理。",
            requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 500)
    private String content;
}
