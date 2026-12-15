package com.campus.runner.controller;

import com.campus.runner.common.Result;
import com.campus.runner.dto.ReviewCreateRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.ReviewService;
import com.campus.runner.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "评价", description = "订单双向评价")
@SecurityRequirement(name = "BearerAuth")
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * 提交评价：DONE 状态下由发布方评跑腿员或接单方评发布者，每方每单一次。
     */
    @Operation(operationId = "createReview", summary = "提交评价",
            description = "订单为 DONE 时，订单参与方提交 1～5 星评价；每方每单只能评价一次。"
                    + "评分 5 星 +2、4 星 +1、3 星 0、2 星 -1、1 星 -2，双方均评价后订单进入 REVIEWED。")
    @PostMapping({"", "/"})
    public Result<ReviewVO> create(@Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestBody ReviewCreateRequest request) {
        return Result.ok(reviewService.createReview(userId, request));
    }

    /**
     * 查看某订单的双向评价。
     */
    @Operation(operationId = "listOrderReviews", summary = "查询订单评价",
            description = "查询某订单已经提交的双向评价列表。")
    @GetMapping("/order/{id}")
    public Result<List<ReviewVO>> listByOrder(
            @Parameter(description = "订单 ID", required = true, example = "1")
            @PathVariable("id") Long orderId) {
        return Result.ok(reviewService.listByOrder(orderId));
    }
}
