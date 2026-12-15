package com.campus.runner.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 订单详情视图对象：在摘要基础上增加备注、联系方式和按时间正序排列的轨迹。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderDetailVO extends OrderListVO {

    private String remark;

    private String contact;

    private List<OrderTrackVO> tracks;
}
