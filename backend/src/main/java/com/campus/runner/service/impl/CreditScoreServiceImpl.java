package com.campus.runner.service.impl;

import com.campus.runner.enums.OrderStatus;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.service.CreditScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 信誉分规则实现。所有分数变化都通过 SysUserMapper.addCreditScore 原子更新，
 * SQL 中使用 LEAST(100, GREATEST(0, ...)) 保证信誉分在 0～100 之间。
 */
@Service
@RequiredArgsConstructor
public class CreditScoreServiceImpl implements CreditScoreService {

    private static final int CANCEL_PENDING_PENALTY = 1;
    private static final int CANCEL_ACCEPTED_PENALTY = 2;
    private static final int TIMEOUT_PENDING_PUBLISHER_PENALTY = 2;
    private static final int TIMEOUT_ACCEPTED_PUBLISHER_PENALTY = 2;
    private static final int TIMEOUT_ACCEPTED_RUNNER_PENALTY = 5;

    private final SysUserMapper sysUserMapper;

    @Override
    public boolean canAcceptOrders(Integer creditScore) {
        return creditScore != null && creditScore >= MIN_ACCEPT_CREDIT_SCORE;
    }

    @Override
    public void applyReviewCredit(Long userId, int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("评分必须在 1 到 5 之间");
        }
        // 5→+2，4→+1，3→0，2→-1，1→-2
        adjustCredit(userId, score - 3);
    }

    @Override
    public void applyCancelPenalty(Long publisherId, OrderStatus fromStatus) {
        if (fromStatus == null) {
            return;
        }
        int delta = switch (fromStatus) {
            case PENDING -> -CANCEL_PENDING_PENALTY;
            case ACCEPTED -> -CANCEL_ACCEPTED_PENALTY;
            default -> 0;
        };
        adjustCredit(publisherId, delta);
    }

    @Override
    public void applyTimeoutPenalty(Long publisherId, Long runnerId, OrderStatus fromStatus) {
        if (fromStatus == null) {
            return;
        }
        switch (fromStatus) {
            case PENDING -> adjustCredit(publisherId, -TIMEOUT_PENDING_PUBLISHER_PENALTY);
            case ACCEPTED -> {
                adjustCredit(publisherId, -TIMEOUT_ACCEPTED_PUBLISHER_PENALTY);
                adjustCredit(runnerId, -TIMEOUT_ACCEPTED_RUNNER_PENALTY);
            }
            default -> {
                // 非 PENDING/ACCEPTED 状态不属于超时自动取消范围
            }
        }
    }

    /**
     * 原子增减信誉分；0 分变化和空用户不写库。
     */
    private void adjustCredit(Long userId, int delta) {
        if (userId == null || delta == 0) {
            return;
        }
        sysUserMapper.addCreditScore(userId, delta);
    }
}
