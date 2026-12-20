package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 联系管理员消息视图对象。
 */
@Data
@Schema(description = "发布方/接单方联系管理员的消息及其回复")
public class ContactMessageVO {

    @Schema(description = "消息 ID", example = "1")
    private Long id;

    @Schema(description = "留言用户 ID", example = "2")
    private Long userId;

    @Schema(description = "留言用户名", example = "student")
    private String username;

    @Schema(description = "留言用户昵称", example = "测试-student")
    private String nickname;

    @Schema(description = "留言用户角色：USER 或 RUNNER", example = "USER")
    private String userRole;

    @Schema(description = "关联订单 ID，可为空", example = "1")
    private Long orderId;

    @Schema(description = "关联订单号，可为空", example = "CR202612201200000001")
    private String orderNo;

    @Schema(description = "留言内容", example = "您好，这个订单联系不上对方，请协助处理。")
    private String content;

    @Schema(description = "管理员回复内容，未回复时为空", example = "已收到，我们会尽快核实处理。")
    private String reply;

    @Schema(description = "处理状态：PENDING 待回复，REPLIED 已回复", example = "PENDING",
            allowableValues = {"PENDING", "REPLIED"})
    private String status;

    @Schema(description = "回复管理员 ID，未回复时为空", example = "1")
    private Long repliedBy;

    @Schema(description = "回复管理员昵称，未回复时为空", example = "管理员")
    private String repliedByName;

    @Schema(description = "回复时间，未回复时为空", example = "2026-12-20 17:30:00")
    private LocalDateTime repliedAt;

    @Schema(description = "留言时间", example = "2026-12-20 17:20:00")
    private LocalDateTime createTime;
}
