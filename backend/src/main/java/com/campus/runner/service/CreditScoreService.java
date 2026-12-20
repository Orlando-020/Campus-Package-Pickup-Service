package com.campus.runner.service;

import com.campus.runner.enums.OrderStatus;

/**
 * 信誉分规则服务：统一处理评价、订单取消、超时自动取消产生的 credit_score 变化。
 *
 * <p>规则（默认 100 分，最高 100 分，最低 0 分）：
 * <ul>
 *     <li>发布方评价跑腿员：被评人按 {@code score - 3} 变化，5 星 +2、4 星 +1、3 星 0、2 星 -1、1 星 -2；</li>
 *     <li>用户取消：发布方取消 PENDING 扣 1 分，取消 ACCEPTED 扣 2 分；</li>
 *     <li>超时自动取消：发布方扣 2 分；若订单为 ACCEPTED，接单跑腿员另扣 5 分；</li>
 *     <li>跑腿员信誉分低于 60 时不得抢单，达到 60 分仍可接单。</li>
 * </ul>
 * 评分与订单状态更新处于同一业务事务中。
 */
public interface CreditScoreService {

    /** 新用户的信誉分。 */
    int DEFAULT_CREDIT_SCORE = 100;

    /** 信誉分下限。 */
    int MIN_CREDIT_SCORE = 0;

    /** 信誉分上限。 */
    int MAX_CREDIT_SCORE = 100;

    /** 跑腿员可以接单的最低信誉分。 */
    int MIN_ACCEPT_CREDIT_SCORE = 60;

    /**
     * 判断信誉分是否达到接单门槛；低于 60 分的跑腿员停止接单。
     */
    boolean canAcceptOrders(Integer creditScore);

    /**
     * 按评价分数调整被评人的信誉分。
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
