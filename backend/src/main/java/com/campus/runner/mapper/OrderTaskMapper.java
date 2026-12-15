package com.campus.runner.mapper;

import com.campus.runner.entity.OrderTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单主表 order_task 的 MyBatis Mapper。
 */
@Mapper
public interface OrderTaskMapper {

    /**
     * 新增订单，自增主键回填到实体的 id 字段。
     */
    int insert(OrderTask orderTask);

    /**
     * 按主键查询订单。
     */
    OrderTask selectById(@Param("id") Long id);

    /**
     * 按主键动态更新非空字段。
     */
    int updateById(OrderTask orderTask);

    /**
     * 分页查询订单列表，按 create_time、id 倒序。
     *
     * @param offset 偏移量，从 0 开始
     * @param limit  每页条数
     */
    List<OrderTask> selectList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计订单总数，配合 PageResult.total 使用。
     */
    long count();

    /**
     * 抢单（乐观锁更新）。
     *
     * <p>仅当订单仍为 PENDING 且版本号与传入的 version 一致时，才写入 runner_id、
     * 把状态改为 ACCEPTED 并把 version 加 1。
     *
     * @param id       订单 ID
     * @param runnerId 接单跑腿员用户 ID
     * @param version  客户端/服务端读取到的版本号
     * @return 受影响行数；返回 0 表示订单已被抢或版本已变化，业务层应返回 409
     */
    int updateForGrab(@Param("id") Long id, @Param("runnerId") Long runnerId, @Param("version") Integer version);
}
