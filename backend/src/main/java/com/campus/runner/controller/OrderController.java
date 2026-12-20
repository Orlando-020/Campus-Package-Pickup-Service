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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "订单", description = "订单发布、大厅、抢单、配送、确认、取消与详情")
@SecurityRequirement(name = "BearerAuth")
public class OrderController {

    private final OrderService orderService;

    /**
     * 发布任务（USER/RUNNER 可发单），初始状态 PENDING 并写入“创建”轨迹。
     */
    @Operation(operationId = "publishOrder", summary = "发布订单",
            description = "发布方创建订单，初始状态为 PENDING 并写入创建轨迹；需 USER 或 RUNNER 角色。"
                    + "可传 waybillPhoto 保存快递单/取件凭证照片 URL。")
    @PostMapping({"", "/"})
    @RequireRole({"USER", "RUNNER"})
    public Result<OrderDetailVO> publish(
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestBody OrderCreateRequest request) {
        return Result.ok(orderService.publish(userId, request));
    }

    /**
     * 我发布的订单（分页 + 可选 status 筛选）。
     */
    @Operation(operationId = "listMyPublishedOrders", summary = "我发布的订单",
            description = "分页查询当前用户发布的订单，可按状态筛选。")
    @GetMapping("/my-published")
    @RequireRole({"USER", "RUNNER"})
    public Result<PageResult<OrderListVO>> myPublished(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @Parameter(description = "订单状态筛选：PENDING、ACCEPTED、DELIVERING、DONE、REVIEWED、CANCELLED；不传表示全部",
                    schema = @Schema(allowableValues = {"PENDING", "ACCEPTED", "DELIVERING", "DONE", "REVIEWED", "CANCELLED"}))
            @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数，最大 100", example = "10")
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(orderService.listMyPublished(userId, status, pageNum, pageSize));
    }

    /**
     * 取消订单：PENDING 由发布方直接取消；ACCEPTED 取消时必须填写说明（路径参数 reason 或请求体均可）。
     */
    @Operation(operationId = "cancelOrder", summary = "取消订单",
            description = "发布方可取消 PENDING 或 ACCEPTED 订单；ACCEPTED 必须填写 reason。"
                    + "取消会按规则扣减发布方信誉分（PENDING -1，ACCEPTED -2）。")
    @PutMapping("/{id}/cancel")
    @RequireRole({"USER", "RUNNER"})
    public Result<OrderDetailVO> cancel(
                @Parameter(description = "订单 ID", required = true, example = "1")
                @PathVariable("id") Long id,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @Parameter(description = "取消原因；ACCEPTED 订单必填，可通过 query 参数传入")
                @RequestParam(value = "reason", required = false) String reason,
                @RequestBody(required = false) CancelOrderRequest request) {
        String effectiveReason = reason;
        if ((effectiveReason == null || effectiveReason.isBlank()) && request != null) {
            effectiveReason = request.getReason();
        }
        return Result.ok(orderService.cancel(userId, id, effectiveReason));
    }

    /**
     * 双方确认送达：发布方确认收货、接单跑腿员确认送达；双方都确认后 DELIVERING 订单变为 DONE。
     */
    @Operation(operationId = "confirmOrder", summary = "确认送达/收货（双方确认）",
            description = "订单发布方调用表示确认收货，当前接单跑腿员调用表示确认送达；"
                    + "若跑腿员先确认送达，订单保持 DELIVERING，待发布方确认收货后变为 DONE；"
                    + "若发布方先确认收货，系统默认送达完成并自动补记跑腿员确认时间，无需跑腿员再次确认，订单直接变为 DONE。"
                    + "操作人必须是订单发布方或当前接单跑腿员，重复确认由 Service 返回 409。")
    @PutMapping("/{id}/confirm")
    @RequireRole({"USER", "RUNNER"})
    public Result<OrderDetailVO> confirm(
                @Parameter(description = "订单 ID", required = true, example = "1")
                @PathVariable("id") Long id,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(orderService.confirm(userId, id));
    }

    /**
     * 接单大厅：所有登录用户可浏览进行中订单（PENDING/ACCEPTED/DELIVERING，接单后保留任务信息），
     * 排除自己发布的订单，双方确认完成后订单退出大厅；支持 task_type_id 筛选与 reward/time 排序；仅 PENDING 可抢单。
     */
    @Operation(operationId = "listHallOrders", summary = "浏览任务大厅",
            description = "返回所有进行中且非当前用户发布的订单（PENDING、ACCEPTED、DELIVERING）；"
                    + "接单后任务信息仍保留展示，双方确认完成变为 DONE（或评价后 REVIEWED）后订单不再占用大厅、"
                    + "自动退出列表。支持任务类型筛选、排序与分页，每条订单包含 publisherCreditScore；"
                    + "只有 PENDING 状态可抢单，且仍要求已认证跑腿员。")
    @GetMapping("/hall")
    public Result<PageResult<OrderListVO>> hall(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @Parameter(description = "任务类型 ID，用于按类型筛选", example = "1")
            @RequestParam(value = "task_type_id", required = false) Long taskTypeId,
            @Parameter(description = "排序字段：time（按创建时间）或 reward（按赏金），默认 time",
                    schema = @Schema(allowableValues = {"time", "reward"}))
            @RequestParam(value = "sortBy", required = false) String sortBy,
            @Parameter(description = "排序方向：asc 或 desc，默认 desc",
                    schema = @Schema(allowableValues = {"asc", "desc"}))
            @RequestParam(value = "sortOrder", required = false) String sortOrder,
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数，最大 100", example = "10")
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(orderService.hall(userId, taskTypeId, sortBy, sortOrder, pageNum, pageSize));
    }

    /**
     * 抢单：调用乐观锁 updateForGrab，成功后状态变为 ACCEPTED 并写入轨迹。
     */
    @Operation(operationId = "grabOrder", summary = "抢单",
            description = "已认证且启用、信誉分不低于 60 的 RUNNER 可抢 PENDING 订单；"
                    + "使用 status=PENDING + version 乐观锁，成功后状态变为 ACCEPTED；"
                    + "信誉分低于 60 返回 403，并发抢单失败返回 409。")
    @PutMapping("/{id}/grab")
    @RequireRole({"RUNNER"})
    public Result<OrderDetailVO> grab(
                @Parameter(description = "订单 ID", required = true, example = "1")
                @PathVariable("id") Long id,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(orderService.grab(userId, id));
    }

    /**
     * 开始配送：仅当前接单跑腿员可将 ACCEPTED 订单变为 DELIVERING；
     * 请求体可选，可携带配送时上传的送达照片 URL。
     */
    @Operation(operationId = "deliverOrder", summary = "开始配送",
            description = "当前接单跑腿员将 ACCEPTED 订单变为 DELIVERING；请求体可选，可携带 deliveryPhoto。")
    @PutMapping("/{id}/deliver")
    @RequireRole({"RUNNER"})
    public Result<OrderDetailVO> deliver(
                @Parameter(description = "订单 ID", required = true, example = "1")
                @PathVariable("id") Long id,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestBody(required = false) DeliverOrderRequest request) {
        String deliveryPhoto = request == null ? null : request.getDeliveryPhoto();
        return Result.ok(orderService.deliver(userId, id, deliveryPhoto));
    }

    /**
     * 我接的单（分页 + 可选 status 筛选），仅已认证跑腿员可用。
     */
    @Operation(operationId = "listMyTakenOrders", summary = "我接的单",
            description = "分页查询当前跑腿员接的单，可按状态筛选；仅已认证且启用的 RUNNER 可用。")
    @GetMapping("/my-taken")
    @RequireRole({"RUNNER"})
    public Result<PageResult<OrderListVO>> myTaken(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @Parameter(description = "订单状态筛选：PENDING、ACCEPTED、DELIVERING、DONE、REVIEWED、CANCELLED；不传表示全部",
                    schema = @Schema(allowableValues = {"PENDING", "ACCEPTED", "DELIVERING", "DONE", "REVIEWED", "CANCELLED"}))
            @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数，最大 100", example = "10")
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(orderService.listMyTaken(userId, status, pageNum, pageSize));
    }

    /**
     * 订单详情（含按时间正序的轨迹），仅发布方、接单方和管理员可见。
     */
    @Operation(operationId = "getOrderDetail", summary = "查询订单详情",
            description = "返回订单详情、按时间正序的轨迹及凭证照片；仅发布方、接单方或 ADMIN 可见。")
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(
                @Parameter(description = "订单 ID", required = true, example = "1")
                @PathVariable("id") Long id,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_ROLE) String role) {
        return Result.ok(orderService.detail(id, userId, role));
    }
}
