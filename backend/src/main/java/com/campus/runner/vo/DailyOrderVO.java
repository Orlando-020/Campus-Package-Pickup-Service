package com.campus.runner.vo;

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
public class DailyOrderVO {

    /**
     * 日期，JSON 输出为 yyyy-MM-dd。
     */
    private LocalDate date;

    /**
     * 当日订单量。
     */
    private Long orderCount;
}
