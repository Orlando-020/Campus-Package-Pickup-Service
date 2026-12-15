package com.campus.runner.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价实体，对应数据库表 review。
 */
@Data
public class Review {

    private Long id;

    private Long orderId;

    private Long reviewerId;

    private Long revieweeId;

    private Integer score;

    private String content;

    private String roleType;

    private LocalDateTime createTime;
}
