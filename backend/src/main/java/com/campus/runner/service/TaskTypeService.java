package com.campus.runner.service;

import com.campus.runner.entity.TaskType;

import java.util.List;

/**
 * 任务类型业务接口。
 */
public interface TaskTypeService {

    /**
     * 查询所有启用的任务类型，按 sort_order 升序。
     */
    List<TaskType> listEnabled();
}
