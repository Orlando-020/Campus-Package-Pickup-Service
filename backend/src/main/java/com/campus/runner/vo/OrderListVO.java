package com.campus.runner.vo;

import com.campus.runner.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单摘要视图对象，用于列表与接单大厅（不包含联系方式和备注等详情字段）。
 */
@Data
public class OrderListVO {

    private Long id;

    private String orderNo;

    private Long taskTypeId;

    private String taskTypeName;

    private Long publisherId;

    private String publisherNickname;

    /**
     * 发布者当前信用分，用于任务大厅展示。
     */
    private Integer publisherCreditScore;

    private Long runnerId;

    private String runnerNickname;

    private BigDecimal reward;

    private String pickupAddr;

    private String deliveryAddr;

    private LocalDateTime expectTime;

    private OrderStatus status;

    private Integer version;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
