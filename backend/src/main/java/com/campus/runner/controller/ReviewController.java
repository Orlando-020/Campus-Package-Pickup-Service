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
 * 订单评价接口，统一前缀 /api/review。当前仅支持发布方评价接单跑腿员。
 */
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
@Tag(name = "评价", description = "订单评价：仅发布方评价接单跑腿员")
@SecurityRequirement(name = "BearerAuth")
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * 提交评价：仅订单发布方可在 DONE 状态下评价接单跑腿员，每单一次。
     */
    @Operation(operationId = "createReview", summary = "发布方评价跑腿员",
            description = "仅订单发布方可在订单为 DONE 时提交 1～5 星评价，每单一次；"
                    + "评分 5 星 +2、4 星 +1、3 星 0、2 星 -1、1 星 -2（信誉分 0～100 封顶保底）；"
                    + "请求体可选 anonymous=true 匿名评价；匿名评价在返回和列表中隐藏评价人 ID 与昵称、显示为“匿名用户”。"
                    + "提交后订单进入 REVIEWED。跑腿员不能给发布方打分，发布方信誉分不因评价变化。")
    @PostMapping({"", "/"})
    public Result<ReviewVO> create(@Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
                @RequestBody ReviewCreateRequest request) {
        return Result.ok(reviewService.createReview(userId, request));
    }

    /**
     * 查看某订单的评价。
     */
    @Operation(operationId = "listOrderReviews", summary = "查询订单评价",
            description = "查询某订单已经提交的评价列表（当前业务为发布方评价跑腿员）。")
    @GetMapping("/order/{id}")
    public Result<List<ReviewVO>> listByOrder(
            @Parameter(description = "订单 ID", required = true, example = "1")
            @PathVariable("id") Long orderId) {
        return Result.ok(reviewService.listByOrder(orderId));
    }
}
