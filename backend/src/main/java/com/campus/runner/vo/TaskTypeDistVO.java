package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 任务类型订单占比统计项。
 */
@Data
@Schema(description = "任务类型订单占比统计项")
public class TaskTypeDistVO {

    @Schema(description = "任务类型 ID", example = "1")
    private Long taskTypeId;

    @Schema(description = "任务类型名称", example = "取快递")
    private String taskTypeName;

    /**
     * 该任务类型的订单数量（包含所有订单状态）。
     */
    @Schema(description = "该任务类型的订单数量（包含所有订单状态）", example = "20")
    private Long orderCount;
}
