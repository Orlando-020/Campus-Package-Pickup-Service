package com.campus.runner.vo;

import com.campus.runner.entity.OrderTrack;
import com.campus.runner.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单轨迹视图对象。
 */
@Data
@Schema(description = "订单轨迹视图对象")
public class OrderTrackVO {

    @Schema(description = "轨迹 ID", example = "1")
    private Long id;

    @Schema(description = "变更前状态；创建订单时为空", example = "PENDING")
    private OrderStatus fromStatus;

    @Schema(description = "变更后状态", example = "ACCEPTED")
    private OrderStatus toStatus;

    @Schema(description = "操作人用户 ID；系统自动操作时为 null", example = "4")
    private Long operatorId;

    @Schema(description = "轨迹描述", example = "抢单成功")
    private String description;

    @Schema(description = "记录时间", example = "2026-12-15 18:05:00")
    private LocalDateTime createTime;

    public static OrderTrackVO from(OrderTrack track) {
        OrderTrackVO vo = new OrderTrackVO();
        vo.setId(track.getId());
        vo.setFromStatus(track.getFromStatus());
        vo.setToStatus(track.getToStatus());
        vo.setOperatorId(track.getOperatorId());
        vo.setDescription(track.getDescription());
        vo.setCreateTime(track.getCreateTime());
        return vo;
    }
}
