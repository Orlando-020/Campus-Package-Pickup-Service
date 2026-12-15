package com.campus.runner.enums;

import lombok.Getter;

/**
 * 订单状态及合法状态流转规则。
 */
@Getter
public enum OrderStatus {

    PENDING("待接单"),
    ACCEPTED("已接单"),
    DELIVERING("配送中"),
    DONE("已完成待评价"),
    REVIEWED("已评价"),
    CANCELLED("已取消");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    /**
     * 判断订单状态能否从 from 流转到 to。
     *
     * <p>合法流转：
     * PENDING → ACCEPTED / CANCELLED；
     * ACCEPTED → DELIVERING / CANCELLED；
     * DELIVERING → DONE；
     * DONE → REVIEWED。
     * REVIEWED 和 CANCELLED 为终态，不能再流转。
     *
     * @param from 变更前状态
     * @param to   变更后状态
     * @return true 表示允许流转；任一参数为 null 时返回 false
     */
    public static boolean canTransfer(OrderStatus from, OrderStatus to) {
        if (from == null || to == null) {
            return false;
        }
        return switch (from) {
            case PENDING -> to == ACCEPTED || to == CANCELLED;
            case ACCEPTED -> to == DELIVERING || to == CANCELLED;
            case DELIVERING -> to == DONE;
            case DONE -> to == REVIEWED;
            case REVIEWED, CANCELLED -> false;
        };
    }
}
