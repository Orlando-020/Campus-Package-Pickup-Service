package com.campus.runner.controller;

import com.campus.runner.common.Result;
import com.campus.runner.dto.ReviewCreateRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.ReviewService;
import com.campus.runner.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 订单评价接口，统一前缀 /api/review。
 */
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * 提交评价：DONE 状态下由发布方评跑腿员或接单方评发布者，每方每单一次。
     */
    @PostMapping({"", "/"})
    public Result<ReviewVO> create(@RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                                   @RequestBody ReviewCreateRequest request) {
        return Result.ok(reviewService.createReview(userId, request));
    }

    /**
     * 查看某订单的双向评价。
     */
    @GetMapping("/order/{id}")
    public Result<List<ReviewVO>> listByOrder(@PathVariable("id") Long orderId) {
        return Result.ok(reviewService.listByOrder(orderId));
    }
}
