package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.service.StatsService;
import com.campus.runner.vo.DailyOrderVO;
import com.campus.runner.vo.RunnerRankVO;
import com.campus.runner.vo.StatsOverviewVO;
import com.campus.runner.vo.TaskTypeDistVO;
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
public class StatsController {

    private final StatsService statsService;

    /**
     * 汇总指标：总用户数、跑腿员数、今日订单、待接单数、完成率、平台交易额。
     */
    @GetMapping("/overview")
    public Result<StatsOverviewVO> overview() {
        return Result.ok(statsService.overview());
    }

    /**
     * 任务类型占比（订单数量，适合饼图）。
     */
    @GetMapping("/task-type-dist")
    public Result<List<TaskTypeDistVO>> taskTypeDist() {
        return Result.ok(statsService.taskTypeDist());
    }

    /**
     * 最近 N 天每日订单量（含今天，没有订单的日期补 0，适合折线图）。
     */
    @GetMapping("/daily-orders")
    public Result<List<DailyOrderVO>> dailyOrders(
            @RequestParam(value = "days", defaultValue = "7") int days) {
        return Result.ok(statsService.dailyOrders(days));
    }

    /**
     * 跑腿员接单量排行（适合柱状图）。
     */
    @GetMapping("/runner-rank")
    public Result<List<RunnerRankVO>> runnerRank(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return Result.ok(statsService.runnerRank(limit));
    }
}
