package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.Result;
import com.campus.runner.dto.AdminOrderStatusRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.AdminOrderService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员全平台订单总览与状态调整接口，统一前缀 /api/admin/order，整类要求 ADMIN 角色。
 */
@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
@RequireRole({"ADMIN"})
@Tag(name = "管理员-订单", description = "管理员全平台订单总览与状态调整（需 ADMIN 角色）")
@SecurityRequirement(name = "BearerAuth")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    /**
     * 全平台订单分页列表：可按 status 和 create_time 范围（startTime/endTime）筛选。
     */
    @Operation(operationId = "adminListOrders", summary = "全平台订单列表",
            description = "管理员分页查询全平台订单，可按状态和创建时间范围筛选；需 ADMIN 角色。")
    @GetMapping("/list")
    public Result<PageResult<OrderListVO>> list(
            @Parameter(description = "订单状态筛选：PENDING、ACCEPTED、DELIVERING、DONE、REVIEWED、CANCELLED；不传表示全部",
                    schema = @Schema(allowableValues = {"PENDING", "ACCEPTED", "DELIVERING", "DONE", "REVIEWED", "CANCELLED"}))
            @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "开始时间，支持 yyyy-MM-dd HH:mm:ss、ISO-8601 或 yyyy-MM-dd")
            @RequestParam(value = "startTime", required = false) String startTime,
            @Parameter(description = "结束时间，支持 yyyy-MM-dd HH:mm:ss、ISO-8601 或 yyyy-MM-dd；仅传日期时取当天 23:59:59")
            @RequestParam(value = "endTime", required = false) String endTime,
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数，最大 100", example = "10")
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(adminOrderService.listOrders(status, startTime, endTime, pageNum, pageSize));
    }

    @Operation(operationId = "adminUpdateOrderStatus", summary = "管理员更改订单状态",
            description = "管理员可将订单调整为任意有效状态（PENDING、ACCEPTED、DELIVERING、DONE、REVIEWED、CANCELLED），"
                    + "不受普通用户状态机限制；变更会写入管理员操作的订单轨迹并增加版本号。"
                    + "目标为 DONE 或 REVIEWED 时自动补齐缺失的双方确认时间；不会修改信誉分或自动生成评价。")
    @PutMapping("/{id}/status")
    public Result<OrderDetailVO> updateStatus(
            @Parameter(description = "订单 ID", required = true, example = "1")
            @PathVariable("id") Long id,
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long adminId,
            @RequestBody AdminOrderStatusRequest request) {
        return Result.ok(adminOrderService.updateOrderStatus(adminId, id, request));
    }
}
