package com.campus.runner.service;

import com.campus.runner.common.PageResult;
import com.campus.runner.dto.AdminOrderStatusRequest;
import com.campus.runner.vo.OrderDetailVO;
import com.campus.runner.vo.OrderListVO;

/**
 * 管理员全平台订单总览业务接口。
 */
public interface AdminOrderService {

    /**
     * 按状态、创建时间范围筛选全平台订单，分页返回。
     *
     * @param status    订单状态，可为空
     * @param startTime 创建时间下限，格式 yyyy-MM-dd HH:mm:ss / ISO-8601 / yyyy-MM-dd
     * @param endTime   创建时间上限，格式同上；只有日期时按当天 23:59:59 处理
     */
    PageResult<OrderListVO> listOrders(String status, String startTime, String endTime,
                                       int pageNum, int pageSize);

    /**
     * 管理员更改订单状态：允许调整为任意有效状态（不受普通用户状态机限制），
     * 记录管理员操作轨迹并返回更新后的订单详情。
     */
    OrderDetailVO updateOrderStatus(Long adminId, Long orderId, AdminOrderStatusRequest request);
}
