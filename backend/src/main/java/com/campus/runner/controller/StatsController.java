package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.service.StatsService;
import com.campus.runner.vo.DailyOrderVO;
import com.campus.runner.vo.RunnerRankVO;
import com.campus.runner.vo.StatsOverviewVO;
import com.campus.runner.vo.TaskTypeDistVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端数据统计接口，统一前缀 /api/admin/stats，整类要求 ADMIN 角色。
 */
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
@RequireRole({"ADMIN"})
@Tag(name = "管理员-统计", description = "管理端数据统计（需 ADMIN 角色）")
@SecurityRequirement(name = "BearerAuth")
public class StatsController {

    private final StatsService statsService;

    /**
     * 汇总指标：总用户数、跑腿员数、今日订单、待接单数、完成率、平台交易额。
     */
    @Operation(operationId = "statsOverview", summary = "平台统计概览",
            description = "返回总用户数、仅统计已认证且启用跑腿员数、今日订单数、待接单数、订单完成率和平台交易额等汇总指标。")
    @GetMapping("/overview")
    public Result<StatsOverviewVO> overview() {
        return Result.ok(statsService.overview());
    }

    /**
     * 任务类型占比（订单数量，适合饼图）。
     */
    @Operation(operationId = "statsTaskTypeDist", summary = "任务类型订单分布",
            description = "返回各任务类型的订单数量分布，包含所有订单状态，适合制作饼图。")
    @GetMapping("/task-type-dist")
    public Result<List<TaskTypeDistVO>> taskTypeDist() {
        return Result.ok(statsService.taskTypeDist());
    }

    /**
     * 最近 N 天每日订单量（含今天，没有订单的日期补 0，适合折线图）。
     */
    @Operation(operationId = "statsDailyOrders", summary = "最近 N 天每日订单量",
            description = "返回最近 N 天每日订单量（含今天，无订单日期补 0），适合制作折线图；days 范围为 1～30。")
    @GetMapping("/daily-orders")
    public Result<List<DailyOrderVO>> dailyOrders(
            @Parameter(description = "统计天数，范围 1～30，默认 7", example = "7")
            @RequestParam(value = "days", defaultValue = "7") int days) {
        return Result.ok(statsService.dailyOrders(days));
    }

    /**
     * 跑腿员接单量排行（适合柱状图）。
     */
    @Operation(operationId = "statsRunnerRank", summary = "跑腿员接单量排行",
            description = "返回历史接单量排行，适合制作柱状图；limit 范围为 1～100。")
    @GetMapping("/runner-rank")
    public Result<List<RunnerRankVO>> runnerRank(
            @Parameter(description = "排行数量，范围 1～100，默认 10", example = "10")
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return Result.ok(statsService.runnerRank(limit));
    }
}
