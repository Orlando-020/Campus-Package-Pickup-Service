package com.campus.runner.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务类型实体，对应数据库表 task_type。
 */
@Data
@Schema(description = "任务类型")
public class TaskType {

    @Schema(description = "任务类型 ID", example = "1")
    private Long id;

    @Schema(description = "任务类型名称", example = "取快递")
    private String name;

    @Schema(description = "任务类型图标标识", example = "express")
    private String icon;

    @Schema(description = "排序值，越小越靠前", example = "1")
    private Integer sortOrder;

    @Schema(description = "创建时间", example = "2026-12-15 18:00:00")
    private LocalDateTime createTime;
}
