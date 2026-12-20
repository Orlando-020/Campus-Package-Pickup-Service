package com.campus.runner.service;

import com.campus.runner.common.PageResult;
import com.campus.runner.dto.OrderCreateRequest;
import com.campus.runner.vo.OrderDetailVO;
import com.campus.runner.vo.OrderListVO;

/**
 * 订单核心业务接口。
 */
public interface OrderService {

    /**
     * 发布订单（USER/RUNNER），初始状态 PENDING，并写入“创建”轨迹。
     */
    OrderDetailVO publish(Long userId, OrderCreateRequest request);

    /**
     * 分页查询我发布的订单，可按状态筛选。
     */
    PageResult<OrderListVO> listMyPublished(Long userId, String status, int pageNum, int pageSize);

    /**
     * 发布方取消订单：PENDING 可直接取消；ACCEPTED 必须填写取消说明。
     */
    OrderDetailVO cancel(Long userId, Long orderId, String reason);

    /**
     * 确认送达/收货：发布方或接单跑腿员各自确认一次；双方都确认后 DELIVERING → DONE。
     */
    OrderDetailVO confirm(Long userId, Long orderId);

    /**
     * 接单大厅：仅进行中订单（PENDING/ACCEPTED/DELIVERING；接单后保留任务信息，双方确认完成后退出），
     * 排除自己发布的订单，支持任务类型筛选与 reward/time 排序；仅 PENDING 订单可抢单。
     */
    PageResult<OrderListVO> hall(Long userId, Long taskTypeId, String sortBy, String sortOrder,
                                 int pageNum, int pageSize);

    /**
     * 已认证且信誉分不低于 60 的跑腿员抢单：PENDING → ACCEPTED（乐观锁）。
     */
    OrderDetailVO grab(Long userId, Long orderId);

    /**
     * 当前接单跑腿员开始配送：ACCEPTED → DELIVERING。
     */
    OrderDetailVO deliver(Long userId, Long orderId, String deliveryPhoto);

    /**
     * 分页查询我接的单，可按状态筛选。
     */
    PageResult<OrderListVO> listMyTaken(Long userId, String status, int pageNum, int pageSize);

    /**
     * 订单详情（含轨迹）：仅发布方、接单方和管理员可见。
     */
    OrderDetailVO detail(Long orderId, Long currentUserId, String currentRole);
}
