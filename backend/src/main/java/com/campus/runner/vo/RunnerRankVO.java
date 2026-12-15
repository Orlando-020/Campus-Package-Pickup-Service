package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 跑腿员接单量排行项。
 */
@Data
@Schema(description = "跑腿员接单量排行项")
public class RunnerRankVO {

    @Schema(description = "跑腿员用户 ID", example = "4")
    private Long runnerId;

    @Schema(description = "跑腿员昵称", example = "测试-runner01")
    private String runnerNickname;

    /**
     * 历史接单总量（order_task.runner_id 指向该跑腿员的订单数）。
     */
    @Schema(description = "历史接单总量（order_task.runner_id 指向该跑腿员的订单数）", example = "18")
    private Long orderCount;
}
