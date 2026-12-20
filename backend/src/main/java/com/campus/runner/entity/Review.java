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

    /**
     * 是否匿名评价：true 时评价列表中隐藏评价人身份，展示为“匿名用户”。
     */
    private Boolean anonymous;

    private LocalDateTime createTime;
}
