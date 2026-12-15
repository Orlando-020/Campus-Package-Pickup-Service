package com.campus.runner.mapper;

import com.campus.runner.entity.TaskType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 任务类型表 task_type 的 MyBatis Mapper。
 */
@Mapper
public interface TaskTypeMapper {

    /**
     * 新增任务类型，自增主键回填到实体的 id 字段。
     */
    int insert(TaskType taskType);

    /**
     * 按主键查询任务类型。
     */
    TaskType selectById(@Param("id") Long id);

    /**
     * 按主键动态更新非空字段。
     */
    int updateById(TaskType taskType);

    /**
     * 查询所有启用的任务类型，按 sort_order、id 升序。
     *
     * <p>当前 task_type 表没有启用状态字段，所有任务类型均视为启用。
     */
    List<TaskType> selectEnabledList();

    /**
     * 分页查询任务类型列表，按 sort_order、id 升序。
     *
     * @param offset 偏移量，从 0 开始
     * @param limit  每页条数
     */
    List<TaskType> selectList(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计任务类型总数，配合 PageResult.total 使用。
     */
    long count();
}
