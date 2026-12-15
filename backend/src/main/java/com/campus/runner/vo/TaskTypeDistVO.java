package com.campus.runner.vo;

import lombok.Data;

/**
 * 任务类型订单占比统计项。
 */
@Data
public class TaskTypeDistVO {

    private Long taskTypeId;

    private String taskTypeName;

    /**
     * 该任务类型的订单数量（包含所有订单状态）。
     */
    private Long orderCount;
}
