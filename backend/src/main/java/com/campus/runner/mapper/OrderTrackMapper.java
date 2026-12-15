package com.campus.runner.mapper;

import com.campus.runner.entity.OrderTrack;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单轨迹表 order_track 的 MyBatis Mapper。
 */
@Mapper
public interface OrderTrackMapper {

    /**
     * 新增订单轨迹，自增主键回填到实体的 id 字段。
     */
    int insert(OrderTrack orderTrack);

    /**
     * 按主键查询订单轨迹。
     */
    OrderTrack selectById(@Param("id") Long id);

    /**
     * 按主键动态更新非空字段。
     */
    int updateById(OrderTrack orderTrack);

    /**
     * 分页查询订单轨迹列表，按 create_time、id 升序。
     *
     * @param offset 偏移量，从 0 开始
     * @param limit  每页条数
     */
    List<OrderTrack> selectList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 查询某个订单的全部轨迹，按 create_time、id 升序（订单进度时间线）。
     */
    List<OrderTrack> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 统计订单轨迹总数，配合 PageResult.total 使用。
     */
    long count();
}
