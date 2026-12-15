package com.campus.runner.vo;

import com.campus.runner.entity.OrderTrack;
import com.campus.runner.enums.OrderStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单轨迹视图对象。
 */
@Data
public class OrderTrackVO {

    private Long id;

    private OrderStatus fromStatus;

    private OrderStatus toStatus;

    private Long operatorId;

    private String description;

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
