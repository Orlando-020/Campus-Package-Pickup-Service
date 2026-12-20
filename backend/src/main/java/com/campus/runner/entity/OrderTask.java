package com.campus.runner.entity;

import com.campus.runner.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体，对应数据库表 order_task。
 */
@Data
public class OrderTask {

    private Long id;

    private String orderNo;

    private Long taskTypeId;

    private Long publisherId;

    private Long runnerId;

    private BigDecimal reward;

    private String pickupAddr;

    private String deliveryAddr;

    private LocalDateTime expectTime;

    private String remark;

    private String contact;

    /**
     * 发单时上传的快递单/取件凭证照片 URL，选填。
     */
    private String waybillPhoto;

    /**
     * 配送时上传的送达照片 URL，选填。
     */
    private String deliveryPhoto;

    /**
     * 发布方确认收货时间；未确认时为 null，双方都确认后订单才会变为 DONE。
     */
    private LocalDateTime publisherConfirmTime;

    /**
     * 接单跑腿员确认送达时间；未确认时为 null，双方都确认后订单才会变为 DONE。
     */
    private LocalDateTime runnerConfirmTime;

    /**
     * 订单状态，MyBatis 默认按枚举名称与 VARCHAR 列互相转换。
     */
    private OrderStatus status;

    /**
     * 乐观锁版本号，抢单时由 OrderTaskMapper.updateForGrab 条件更新并自增。
     */
    private Integer version;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
