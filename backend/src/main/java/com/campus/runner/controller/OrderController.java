package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.Result;
import com.campus.runner.dto.CancelOrderRequest;
import com.campus.runner.dto.DeliverOrderRequest;
import com.campus.runner.dto.OrderCreateRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.OrderService;
import com.campus.runner.vo.OrderDetailVO;
import com.campus.runner.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口，统一前缀 /api/order。
 *
 * <p>发布方（USER/RUNNER）发布、取消、确认订单；接单方（role=RUNNER 且 cert_status=2）
 * 浏览大厅、抢单、开始配送、查看接单列表；订单详情仅发布方、接单方和管理员可见。
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 发布任务（USER/RUNNER 可发单），初始状态 PENDING 并写入“创建”轨迹。
     */
    @PostMapping({"", "/"})
    @RequireRole({"USER", "RUNNER"})
    public Result<OrderDetailVO> publish(@RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                                         @RequestBody OrderCreateRequest request) {
        return Result.ok(orderService.publish(userId, request));
    }

    /**
     * 我发布的订单（分页 + 可选 status 筛选）。
     */
    @GetMapping("/my-published")
    @RequireRole({"USER", "RUNNER"})
    public Result<PageResult<OrderListVO>> myPublished(
            @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(orderService.listMyPublished(userId, status, pageNum, pageSize));
    }

    /**
     * 取消订单：PENDING 由发布方直接取消；ACCEPTED 取消时必须填写说明（路径参数 reason 或请求体均可）。
     */
    @PutMapping("/{id}/cancel")
    @RequireRole({"USER", "RUNNER"})
    public Result<OrderDetailVO> cancel(@PathVariable("id") Long id,
                                        @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                                        @RequestParam(value = "reason", required = false) String reason,
                                        @RequestBody(required = false) CancelOrderRequest request) {
        String effectiveReason = reason;
        if ((effectiveReason == null || effectiveReason.isBlank()) && request != null) {
            effectiveReason = request.getReason();
        }
        return Result.ok(orderService.cancel(userId, id, effectiveReason));
    }

    /**
     * 确认完成：仅发布方可将 DELIVERING 订单变为 DONE。
     */
    @PutMapping("/{id}/confirm")
    @RequireRole({"USER", "RUNNER"})
    public Result<OrderDetailVO> confirm(@PathVariable("id") Long id,
                                         @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(orderService.confirm(userId, id));
    }

    /**
     * 接单大厅：所有登录用户可浏览（仅 PENDING、排除自己发布的订单），
     * 支持 task_type_id 筛选与 reward/time 排序；抢单仍要求已认证跑腿员。
     */
    @GetMapping("/hall")
    public Result<PageResult<OrderListVO>> hall(
            @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @RequestParam(value = "task_type_id", required = false) Long taskTypeId,
            @RequestParam(value = "sortBy", required = false) String sortBy,
            @RequestParam(value = "sortOrder", required = false) String sortOrder,
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(orderService.hall(userId, taskTypeId, sortBy, sortOrder, pageNum, pageSize));
    }

    /**
     * 抢单：调用乐观锁 updateForGrab，成功后状态变为 ACCEPTED 并写入轨迹。
     */
    @PutMapping("/{id}/grab")
    @RequireRole({"RUNNER"})
    public Result<OrderDetailVO> grab(@PathVariable("id") Long id,
                                      @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(orderService.grab(userId, id));
    }

    /**
     * 开始配送：仅当前接单跑腿员可将 ACCEPTED 订单变为 DELIVERING；
     * 请求体可选，可携带配送时上传的送达照片 URL。
     */
    @PutMapping("/{id}/deliver")
    @RequireRole({"RUNNER"})
    public Result<OrderDetailVO> deliver(@PathVariable("id") Long id,
                                         @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                                         @RequestBody(required = false) DeliverOrderRequest request) {
        String deliveryPhoto = request == null ? null : request.getDeliveryPhoto();
        return Result.ok(orderService.deliver(userId, id, deliveryPhoto));
    }

    /**
     * 我接的单（分页 + 可选 status 筛选），仅已认证跑腿员可用。
     */
    @GetMapping("/my-taken")
    @RequireRole({"RUNNER"})
    public Result<PageResult<OrderListVO>> myTaken(
            @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(orderService.listMyTaken(userId, status, pageNum, pageSize));
    }

    /**
     * 订单详情（含按时间正序的轨迹），仅发布方、接单方和管理员可见。
     */
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable("id") Long id,
                                        @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                                        @RequestAttribute(JwtInterceptor.ATTR_ROLE) String role) {
        return Result.ok(orderService.detail(id, userId, role));
    }
}
