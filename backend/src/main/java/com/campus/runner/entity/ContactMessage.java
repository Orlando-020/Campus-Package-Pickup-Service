package com.campus.runner.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布方/接单方联系管理员的消息实体，对应数据库表 contact_message。
 */
@Data
public class ContactMessage {

    private Long id;

    private Long userId;

    private Long orderId;

    private String content;

    private String reply;

    private String status;

    private Long repliedBy;

    private LocalDateTime repliedAt;

    private LocalDateTime createTime;
}
