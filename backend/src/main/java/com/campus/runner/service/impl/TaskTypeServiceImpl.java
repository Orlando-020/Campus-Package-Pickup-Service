package com.campus.runner.service.impl;

import com.campus.runner.entity.TaskType;
import com.campus.runner.mapper.TaskTypeMapper;
import com.campus.runner.service.TaskTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 任务类型业务实现。
 */
@Service
@RequiredArgsConstructor
public class TaskTypeServiceImpl implements TaskTypeService {

    private final TaskTypeMapper taskTypeMapper;

    @Override
    public List<TaskType> listEnabled() {
        // 当前 task_type 表没有启用状态字段，所有初始化类型均视为启用
        return taskTypeMapper.selectEnabledList();
    }
}
