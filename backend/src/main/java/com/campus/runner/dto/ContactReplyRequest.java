package com.campus.runner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理员回复联系消息的请求。
 */
@Data
@Schema(description = "管理员回复发布方/接单方留言的请求")
public class ContactReplyRequest {

    @Schema(description = "管理员回复内容，不能为空，最多 500 字", example = "已收到，我们会尽快核实处理。",
            requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 500)
    private String reply;
}
