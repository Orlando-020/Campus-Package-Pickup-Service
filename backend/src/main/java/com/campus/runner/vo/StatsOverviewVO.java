package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端统计概览。
 */
@Data
@Schema(description = "管理端统计概览")
public class StatsOverviewVO {

    /**
     * 平台注册用户总数（全部 sys_user 账号）。
     */
    @Schema(description = "平台注册用户总数（全部 sys_user 账号）", example = "25")
    private Long userCount;

    /**
     * 已认证且处于启用状态的跑腿员数（role=RUNNER、cert_status=2、status=1）。
     */
    @Schema(description = "已认证且处于启用状态的跑腿员数", example = "5")
    private Long runnerCount;

    /**
     * 今日创建的订单数（按数据库当前日期计算）。
     */
    @Schema(description = "今日创建的订单数（按数据库当前日期计算）", example = "7")
    private Long todayOrderCount;

    /**
     * 待接单订单数（status=PENDING）。
     */
    @Schema(description = "待接单订单数（status=PENDING）", example = "3")
    private Long pendingOrderCount;

    /**
     * 全平台订单总数。
     */
    @Schema(description = "全平台订单总数", example = "60")
    private Long totalOrderCount;

    /**
     * 已完成订单数（status 为 DONE 或 REVIEWED）。
     */
    @Schema(description = "已完成订单数（status 为 DONE 或 REVIEWED）", example = "42")
    private Long completedOrderCount;

    /**
     * 完成率：completedOrderCount / totalOrderCount，保留 4 位小数；没有订单时为 0.0000。
     */
    @Schema(description = "完成率：completedOrderCount / totalOrderCount，保留 4 位小数；没有订单时为 0.0000", example = "0.7000")
    private BigDecimal completionRate;

    /**
     * 平台交易额：已完成订单（DONE / REVIEWED）的赏金总额。
     */
    @Schema(description = "平台交易额：已完成订单（DONE / REVIEWED）的赏金总额", example = "862.50")
    private BigDecimal totalAmount;
}
