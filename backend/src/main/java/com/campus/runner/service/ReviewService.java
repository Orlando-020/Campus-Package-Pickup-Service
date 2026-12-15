package com.campus.runner.service;

import com.campus.runner.dto.ReviewCreateRequest;
import com.campus.runner.vo.ReviewVO;

import java.util.List;

/**
 * 订单评价业务接口。
 */
public interface ReviewService {

    /**
     * 提交评价：DONE 状态下由发布方评跑腿员或接单方评发布者；
     * 双方均评价后订单变为 REVIEWED，并按 (score - 3) 调整被评人信用分。
     */
    ReviewVO createReview(Long userId, ReviewCreateRequest request);

    /**
     * 查询某订单的双向评价。
     */
    List<ReviewVO> listByOrder(Long orderId);
}
