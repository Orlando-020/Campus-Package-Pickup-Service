package com.campus.runner.service;

/**
 * 超时订单自动取消业务接口。
 */
public interface OrderTimeoutService {

    /**
     * 扫描并取消超过 expect_time + X 仍处于 PENDING/ACCEPTED 的订单。
     *
     * @return 本次实际取消的订单数量
     */
    int cancelExpiredOrders();
}
