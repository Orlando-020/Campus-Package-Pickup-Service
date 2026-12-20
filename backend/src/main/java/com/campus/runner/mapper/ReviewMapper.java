package com.campus.runner.mapper;

import com.campus.runner.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评价表 review 的 MyBatis Mapper。
 */
@Mapper
public interface ReviewMapper {

    /**
     * 新增评价，自增主键回填到实体的 id 字段。
     */
    int insert(Review review);

    /**
     * 按主键查询评价。
     */
    Review selectById(@Param("id") Long id);

    /**
     * 按主键动态更新非空字段。
     */
    int updateById(Review review);

    /**
     * 查询某个订单的全部评价，按 create_time、id 升序。
     */
    List<Review> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 查询某个评价人对某个订单的评价，用于重复评价校验。
     */
    Review selectByOrderAndReviewer(@Param("orderId") Long orderId, @Param("reviewerId") Long reviewerId);

    /**
     * 分页查询评价列表，按 create_time、id 倒序。
     *
     * @param offset 偏移量，从 0 开始
     * @param limit  每页条数
     */
    List<Review> selectList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计评价总数，配合 PageResult.total 使用。
     */
    long count();

    /**
     * 物理删除某用户作为评价人或被评价人的全部评价，用于注销账户时的数据消除。
     */
    int deleteByUser(@Param("userId") Long userId);
}
