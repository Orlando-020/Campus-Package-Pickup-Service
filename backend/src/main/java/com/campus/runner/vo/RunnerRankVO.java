package com.campus.runner.vo;

import lombok.Data;

/**
 * 跑腿员接单量排行项。
 */
@Data
public class RunnerRankVO {

    private Long runnerId;

    private String runnerNickname;

    /**
     * 历史接单总量（order_task.runner_id 指向该跑腿员的订单数）。
     */
    private Long orderCount;
}
