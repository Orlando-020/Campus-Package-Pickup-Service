package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.Result;
import com.campus.runner.service.AdminOrderService;
import com.campus.runner.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员全平台订单总览接口，统一前缀 /api/admin/order，整类要求 ADMIN 角色。
 */
@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
@RequireRole({"ADMIN"})
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    /**
     * 全平台订单分页列表：可按 status 和 create_time 范围（startTime/endTime）筛选。
     */
    @GetMapping("/list")
    public Result<PageResult<OrderListVO>> list(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(adminOrderService.listOrders(status, startTime, endTime, pageNum, pageSize));
    }
}
