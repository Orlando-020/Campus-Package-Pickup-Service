package com.campus.runner.vo;

import com.campus.runner.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单摘要视图对象，用于列表与接单大厅（不包含联系方式和备注等详情字段）。
 */
@Data
@Schema(description = "订单摘要视图对象，用于列表与接单大厅（不包含联系方式和备注等详情字段）")
public class OrderListVO {

    @Schema(description = "订单 ID", example = "1")
    private Long id;

    @Schema(description = "订单号", example = "CR202612151800001234")
    private String orderNo;

    @Schema(description = "任务类型 ID", example = "1")
    private Long taskTypeId;

    @Schema(description = "任务类型名称", example = "取快递")
    private String taskTypeName;

    @Schema(description = "发布方用户 ID", example = "2")
    private Long publisherId;

    @Schema(description = "发布方昵称", example = "测试-student")
    private String publisherNickname;

    /**
     * 发布者当前信用分，用于任务大厅展示。
     */
    @Schema(description = "发布者当前信用分，用于任务大厅展示", example = "100")
    private Integer publisherCreditScore;

    @Schema(description = "接单跑腿员用户 ID；未接单时为 null", example = "4")
    private Long runnerId;

    @Schema(description = "接单跑腿员昵称；未接单时为 null", example = "测试-runner01")
    private String runnerNickname;

    @Schema(description = "赏金，单位元", example = "15.50")
    private BigDecimal reward;

    @Schema(description = "取件/购买/办理地点", example = "菜鸟驿站A")
    private String pickupAddr;

    @Schema(description = "送达地点", example = "1号宿舍楼")
    private String deliveryAddr;

    @Schema(description = "期望完成时间", example = "2026-12-16 18:00:00")
    private LocalDateTime expectTime;

    @Schema(description = "订单状态：PENDING、ACCEPTED、DELIVERING、DONE、REVIEWED、CANCELLED", example = "PENDING")
    private OrderStatus status;

    @Schema(description = "乐观锁版本号", example = "0")
    private Integer version;

    @Schema(description = "创建时间", example = "2026-12-15 18:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-12-15 18:00:00")
    private LocalDateTime updateTime;
}
