package com.campus.runner.vo;

import com.campus.runner.entity.Review;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价视图对象，包含评价双方昵称。
 */
@Data
public class ReviewVO {

    private Long id;

    private Long orderId;

    private Long reviewerId;

    private String reviewerNickname;

    private Long revieweeId;

    private String revieweeNickname;

    private Integer score;

    private String content;

    private String roleType;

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
