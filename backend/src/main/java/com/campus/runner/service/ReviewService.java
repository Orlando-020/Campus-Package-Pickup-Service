package com.campus.runner.service;

import com.campus.runner.dto.ReviewCreateRequest;
import com.campus.runner.vo.ReviewVO;

import java.util.List;

/**
 * 订单评价业务接口。
 */
public interface ReviewService {

    /**
     * 提交评价：仅订单发布方可在 DONE 状态下评价接单跑腿员，可选匿名展示；
     * 提交后订单变为 REVIEWED，并按 (score - 3) 调整被评跑腿员的信誉分。
     */
    ReviewVO createReview(Long userId, ReviewCreateRequest request);

    /**
     * 查询某订单的评价列表。
     */
    List<ReviewVO> listByOrder(Long orderId);
}
