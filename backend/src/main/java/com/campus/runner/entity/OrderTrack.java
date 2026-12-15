package com.campus.runner.entity;

import com.campus.runner.enums.OrderStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单轨迹实体，对应数据库表 order_track。
 */
@Data
public class OrderTrack {

    private Long id;

    private Long orderId;

    private OrderStatus fromStatus;

    private OrderStatus toStatus;

    private Long operatorId;

    private String description;

    private LocalDateTime createTime;
}
