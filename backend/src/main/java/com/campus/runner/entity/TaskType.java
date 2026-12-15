package com.campus.runner.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务类型实体，对应数据库表 task_type。
 */
@Data
public class TaskType {

    private Long id;

    private String name;

    private String icon;

    private Integer sortOrder;

    private LocalDateTime createTime;
}
