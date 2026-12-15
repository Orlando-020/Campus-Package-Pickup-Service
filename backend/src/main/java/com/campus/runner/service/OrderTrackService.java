package com.campus.runner.service;

import com.campus.runner.enums.OrderStatus;

/**
 * 订单轨迹记录业务接口：所有订单状态变更统一通过 recordTrack 写入轨迹。
 */
public interface OrderTrackService {

    /**
     * 写入一条订单轨迹。
     *
     * @param orderId     订单 ID
     * @param from        变更前状态；创建订单时传 null
     * @param to          变更后状态
     * @param description 轨迹描述，如“创建”“抢单成功”“确认完成”
     */
    void recordTrack(Long orderId, OrderStatus from, OrderStatus to, String description);
}
