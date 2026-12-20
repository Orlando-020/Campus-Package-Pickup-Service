package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情视图对象：在摘要基础上增加备注、联系方式、双方确认送达时间和按时间正序排列的轨迹。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "订单详情视图对象：在摘要基础上增加备注、联系方式、双方确认送达时间和按时间正序排列的轨迹")
public class OrderDetailVO extends OrderListVO {

    @Schema(description = "备注，最多 500 字", example = "取件码 1234")
    private String remark;

    @Schema(description = "联系方式", example = "13800000000")
    private String contact;

    /**
     * 发单时上传的快递单/取件凭证照片 URL。
     */
    @Schema(description = "发单时上传的快递单/取件凭证照片 URL", example = "/uploads/waybill.png")
    private String waybillPhoto;

    /**
     * 配送时上传的送达照片 URL。
     */
    @Schema(description = "配送时上传的送达照片 URL", example = "/uploads/delivery.png")
    private String deliveryPhoto;

    @Schema(description = "发布方确认收货时间；未确认时为 null，发布方和跑腿员都确认后订单变为 DONE",
            example = "2026-12-20 16:00:00")
    private LocalDateTime publisherConfirmTime;

    @Schema(description = "接单跑腿员确认送达时间；未确认时为 null，发布方和跑腿员都确认后订单变为 DONE",
            example = "2026-12-20 15:58:00")
    private LocalDateTime runnerConfirmTime;

    @Schema(description = "按时间正序排列的订单轨迹")
    private List<OrderTrackVO> tracks;
}
