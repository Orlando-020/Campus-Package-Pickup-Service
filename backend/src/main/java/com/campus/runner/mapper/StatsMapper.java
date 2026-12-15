package com.campus.runner.mapper;

import com.campus.runner.vo.DailyOrderVO;
import com.campus.runner.vo.RunnerRankVO;
import com.campus.runner.vo.StatsOverviewVO;
import com.campus.runner.vo.TaskTypeDistVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 管理端数据统计的 MyBatis Mapper，集中存放 COUNT / GROUP BY / DATE(create_time) 聚合 SQL。
 */
@Mapper
public interface StatsMapper {

    /**
     * 一次查询汇总指标：用户总数、已认证且启用的跑腿员数、今日订单数、待接单数、
     * 订单总数、已完成订单数、已完成订单交易额。
     */
    StatsOverviewVO selectOverview();

    /**
     * 按任务类型统计订单数量（包含暂时没有订单的任务类型）。
     */
    List<TaskTypeDistVO> selectTaskTypeDist();

    /**
     * 按 DATE(create_time) 统计 [startDate, endDateExclusive) 区间内每日订单量。
     */
    List<DailyOrderVO> selectDailyOrderCounts(@Param("startDate") LocalDate startDate,
                                             @Param("endDateExclusive") LocalDate endDateExclusive);

    /**
     * 按跑腿员统计接单量（order_task.runner_id 非空），按接单量倒序取前 limit 名。
     */
    List<RunnerRankVO> selectRunnerRank(@Param("limit") int limit);
}
