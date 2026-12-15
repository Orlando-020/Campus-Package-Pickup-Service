package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.ResultCode;
import com.campus.runner.mapper.StatsMapper;
import com.campus.runner.service.StatsService;
import com.campus.runner.vo.DailyOrderVO;
import com.campus.runner.vo.RunnerRankVO;
import com.campus.runner.vo.StatsOverviewVO;
import com.campus.runner.vo.TaskTypeDistVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端数据统计业务实现。
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private static final int MAX_DAYS = 30;
    private static final int MAX_RANK_LIMIT = 100;

    private final StatsMapper statsMapper;

    @Override
    public StatsOverviewVO overview() {
        StatsOverviewVO overview = statsMapper.selectOverview();
        if (overview == null) {
            overview = new StatsOverviewVO();
        }
        overview.setUserCount(zeroIfNull(overview.getUserCount()));
        overview.setRunnerCount(zeroIfNull(overview.getRunnerCount()));
        overview.setTodayOrderCount(zeroIfNull(overview.getTodayOrderCount()));
        overview.setPendingOrderCount(zeroIfNull(overview.getPendingOrderCount()));
        overview.setTotalOrderCount(zeroIfNull(overview.getTotalOrderCount()));
        overview.setCompletedOrderCount(zeroIfNull(overview.getCompletedOrderCount()));

        long total = overview.getTotalOrderCount();
        long completed = overview.getCompletedOrderCount();
        overview.setCompletionRate(total == 0
                ? BigDecimal.ZERO.setScale(4)
                : BigDecimal.valueOf(completed)
                .divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP));
        BigDecimal totalAmount = overview.getTotalAmount() == null ? BigDecimal.ZERO : overview.getTotalAmount();
        overview.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        return overview;
    }

    @Override
    public List<TaskTypeDistVO> taskTypeDist() {
        return statsMapper.selectTaskTypeDist();
    }

    @Override
    public List<DailyOrderVO> dailyOrders(int days) {
        if (days < 1 || days > MAX_DAYS) {
            throw new BizException(ResultCode.BAD_REQUEST, "days 必须在 1 到 30 之间");
        }
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days - 1L);
        List<DailyOrderVO> rows = statsMapper.selectDailyOrderCounts(startDate, today.plusDays(1));
        Map<LocalDate, Long> countByDate = new HashMap<>();
        for (DailyOrderVO row : rows) {
            if (row.getDate() != null) {
                countByDate.put(row.getDate(), row.getOrderCount() == null ? 0L : row.getOrderCount());
            }
        }

        List<DailyOrderVO> result = new ArrayList<>(days);
        for (LocalDate date = startDate; !date.isAfter(today); date = date.plusDays(1)) {
            result.add(new DailyOrderVO(date, countByDate.getOrDefault(date, 0L)));
        }
        return result;
    }

    @Override
    public List<RunnerRankVO> runnerRank(int limit) {
        if (limit < 1 || limit > MAX_RANK_LIMIT) {
            throw new BizException(ResultCode.BAD_REQUEST, "limit 必须在 1 到 100 之间");
        }
        return statsMapper.selectRunnerRank(limit);
    }

    private Long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}
