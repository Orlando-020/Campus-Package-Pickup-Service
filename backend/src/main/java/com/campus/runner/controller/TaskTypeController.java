package com.campus.runner.controller;

import com.campus.runner.common.Result;
import com.campus.runner.entity.TaskType;
import com.campus.runner.service.TaskTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "任务类型", description = "任务类型字典查询")
@SecurityRequirement(name = "BearerAuth")
public class TaskTypeController {

    private final TaskTypeService taskTypeService;

    /**
     * 查询所有启用的任务类型（按 sort_order 升序）。
     */
    @Operation(operationId = "listTaskTypes", summary = "查询任务类型列表",
            description = "返回所有启用的任务类型，按 sortOrder 升序排列，供发单页和筛选器使用。")
    @GetMapping("/list")
    public Result<List<TaskType>> list() {
        return Result.ok(taskTypeService.listEnabled());
    }
}
