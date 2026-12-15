package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 每日订单量统计项。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "每日订单量统计项")
public class DailyOrderVO {

    /**
     * 日期，JSON 输出为 yyyy-MM-dd。
     */
    @Schema(description = "统计日期，JSON 输出为 yyyy-MM-dd", example = "2026-12-15")
    private LocalDate date;

    /**
     * 当日订单量。
     */
    @Schema(description = "当日订单量", example = "12")
    private Long orderCount;
}
