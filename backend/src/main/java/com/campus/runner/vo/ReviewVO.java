package com.campus.runner.vo;

import com.campus.runner.entity.Review;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价视图对象，包含评价双方昵称。
 */
@Data
@Schema(description = "评价视图对象，包含评价双方昵称")
public class ReviewVO {

    @Schema(description = "评价 ID", example = "1")
    private Long id;

    @Schema(description = "订单 ID", example = "1")
    private Long orderId;

    @Schema(description = "评价人用户 ID", example = "2")
    private Long reviewerId;

    @Schema(description = "评价人昵称", example = "测试-student")
    private String reviewerNickname;

    @Schema(description = "被评人用户 ID", example = "4")
    private Long revieweeId;

    @Schema(description = "被评人昵称", example = "测试-runner01")
    private String revieweeNickname;

    @Schema(description = "评分，1～5 星", example = "5", minimum = "1", maximum = "5")
    private Integer score;

    @Schema(description = "评价内容", example = "配送很快")
    private String content;

    @Schema(description = "评价方向：USER_TO_RUNNER 或 RUNNER_TO_USER",
            allowableValues = {"USER_TO_RUNNER", "RUNNER_TO_USER"}, example = "USER_TO_RUNNER")
    private String roleType;

    @Schema(description = "评价时间", example = "2026-12-15 19:00:00")
    private LocalDateTime createTime;

    public static ReviewVO from(Review review, String reviewerNickname, String revieweeNickname) {
        ReviewVO vo = new ReviewVO();
        vo.setId(review.getId());
        vo.setOrderId(review.getOrderId());
        vo.setReviewerId(review.getReviewerId());
        vo.setReviewerNickname(reviewerNickname);
        vo.setRevieweeId(review.getRevieweeId());
        vo.setRevieweeNickname(revieweeNickname);
        vo.setScore(review.getScore());
        vo.setContent(review.getContent());
        vo.setRoleType(review.getRoleType());
        vo.setCreateTime(review.getCreateTime());
        return vo;
    }
}
