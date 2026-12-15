package com.campus.runner.service;

import com.campus.runner.vo.DailyOrderVO;
import com.campus.runner.vo.RunnerRankVO;
import com.campus.runner.vo.StatsOverviewVO;
import com.campus.runner.vo.TaskTypeDistVO;

import java.util.List;

/**
 * 管理端数据统计业务接口。
 */
public interface StatsService {

    /**
     * 汇总指标：用户数、跑腿员数、今日订单、待接单数、完成率、平台交易额等。
     */
    StatsOverviewVO overview();

    /**
     * 任务类型订单占比（数量，包含无订单的类型）。
     */
    List<TaskTypeDistVO> taskTypeDist();

    /**
     * 最近 days 天（含今天）的每日订单量，没有订单的日期补 0。
     */
    List<DailyOrderVO> dailyOrders(int days);

    /**
     * 跑腿员接单量排行前 limit 名。
     */
    List<RunnerRankVO> runnerRank(int limit);
}
