package com.campus.runner.controller;

import com.campus.runner.common.Result;
import com.campus.runner.entity.TaskType;
import com.campus.runner.service.TaskTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 任务类型接口。
 */
@RestController
@RequestMapping("/api/task-type")
@RequiredArgsConstructor
public class TaskTypeController {

    private final TaskTypeService taskTypeService;

    /**
     * 查询所有启用的任务类型（按 sort_order 升序）。
     */
    @GetMapping("/list")
    public Result<List<TaskType>> list() {
        return Result.ok(taskTypeService.listEnabled());
    }
}
