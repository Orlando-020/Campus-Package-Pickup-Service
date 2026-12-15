package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发布订单请求。同时兼容 snake_case（如 task_type_id）与 camelCase（如 taskTypeId）字段名。
 */
@Data
@Schema(description = "发布订单请求；同时兼容 snake_case 与 camelCase 字段名")
public class OrderCreateRequest {

    /**
     * 任务类型 ID。
     */
    @Schema(description = "任务类型 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("task_type_id")
    private Long taskTypeId;

    /**
     * 赏金，单位元，最多两位小数。
     */
    @Schema(description = "赏金，单位元，必须大于 0 且最多两位小数", example = "15.50",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal reward;

    /**
     * 取件/购买/办理地点。
     */
    @Schema(description = "取件/购买/办理地点，最多 255 字", example = "菜鸟驿站A",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("pickup_addr")
    private String pickupAddr;

    /**
     * 送达地点。
     */
    @Schema(description = "送达地点，最多 255 字", example = "1号宿舍楼",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("delivery_addr")
    private String deliveryAddr;

    /**
     * 期望完成时间，支持 yyyy-MM-dd HH:mm:ss 或 ISO-8601 格式。
     */
    @Schema(description = "期望完成时间，必须晚于当前时间；支持 yyyy-MM-dd HH:mm:ss 或 ISO-8601 格式",
            example = "2026-12-16 18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonAlias("expect_time")
    private LocalDateTime expectTime;

    /**
     * 备注，可为空。
     */
    @Schema(description = "备注，可为空，最多 500 字", example = "取件码 1234")
    private String remark;

    /**
     * 联系方式。
     */
    @Schema(description = "联系方式，最多 50 字", example = "13800000000",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String contact;

    /**
     * 发单时上传的快递单/取件凭证照片 URL，选填。
     */
    @Schema(description = "发单时上传的快递单/取件凭证照片 URL，选填", example = "/uploads/waybill.png")
    @JsonAlias("waybill_photo")
    private String waybillPhoto;
}
