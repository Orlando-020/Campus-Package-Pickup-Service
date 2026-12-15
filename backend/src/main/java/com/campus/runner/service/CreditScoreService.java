package com.campus.runner.service;

import com.campus.runner.enums.OrderStatus;

/**
 * 信用分规则服务：统一处理评价、订单取消、超时自动取消产生的 credit_score 变化。
 *
 * <p>规则（默认信用分 100，最低 0）：
 * <ul>
 *     <li>评价：被评人按 {@code score - 3} 变化，5 星 +2、4 星 +1、3 星 0、2 星 -1、1 星 -2；</li>
 *     <li>用户取消：发布方取消 PENDING 扣 1 分，取消 ACCEPTED 扣 2 分；</li>
 *     <li>超时自动取消：发布方扣 2 分；若订单为 ACCEPTED，接单跑腿员另扣 5 分。</li>
 * </ul>
 * 评分与订单状态更新处于同一业务事务中。
 */
public interface CreditScoreService {

    /**
     * 按评价分数调整被评人的信用分。
     *
     * @param userId 被评人用户 ID
     * @param score  1～5 星评分
     */
    void applyReviewCredit(Long userId, int score);

    /**
     * 发布方手动取消订单时扣分。
     *
     * @param publisherId 发布方用户 ID
     * @param fromStatus  取消前状态（PENDING / ACCEPTED）
     */
    void applyCancelPenalty(Long publisherId, OrderStatus fromStatus);

    /**
     * 系统超时自动取消订单时扣分。
     *
     * @param publisherId 发布方用户 ID
     * @param runnerId    接单跑腿员用户 ID；PENDING 订单为 null
     * @param fromStatus  取消前状态（PENDING / ACCEPTED）
     */
    void applyTimeoutPenalty(Long publisherId, Long runnerId, OrderStatus fromStatus);
}
