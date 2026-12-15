package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发布订单请求。同时兼容 snake_case（如 task_type_id）与 camelCase（如 taskTypeId）字段名。
 */
@Data
public class OrderCreateRequest {

    /**
     * 任务类型 ID。
     */
    @JsonAlias("task_type_id")
    private Long taskTypeId;

    /**
     * 赏金，单位元，最多两位小数。
     */
    private BigDecimal reward;

    /**
     * 取件/购买/办理地点。
     */
    @JsonAlias("pickup_addr")
    private String pickupAddr;

    /**
     * 送达地点。
     */
    @JsonAlias("delivery_addr")
    private String deliveryAddr;

    /**
     * 期望完成时间，支持 yyyy-MM-dd HH:mm:ss 或 ISO-8601 格式。
     */
    @JsonAlias("expect_time")
    private LocalDateTime expectTime;

    /**
     * 备注，可为空。
     */
    private String remark;

    /**
     * 联系方式。
     */
    private String contact;

    /**
     * 发单时上传的快递单/取件凭证照片 URL，选填。
     */
    @JsonAlias("waybill_photo")
    private String waybillPhoto;
}
