package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.dto.RunnerAuditRequest;
import com.campus.runner.service.RunnerAuditService;
import com.campus.runner.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理员跑腿员认证审核接口，统一前缀 /api/admin/runner，整类要求 ADMIN 角色。
 */
@RestController
@RequestMapping("/api/admin/runner")
@RequiredArgsConstructor
@RequireRole({"ADMIN"})
@Tag(name = "管理员-审核", description = "管理员跑腿员认证审核（需 ADMIN 角色）")
@SecurityRequirement(name = "BearerAuth")
public class RunnerAuditController {

    private final RunnerAuditService runnerAuditService;

    /**
     * 待审核跑腿员列表（cert_status=1），按更新时间升序。
     */
    @Operation(operationId = "adminListPendingRunners", summary = "待审核跑腿员列表",
            description = "查询 cert_status=1 的待审核跑腿员，按更新时间升序排列。")
    @GetMapping("/pending")
    public Result<List<UserVO>> pending() {
        return Result.ok(runnerAuditService.listPending());
    }

    /**
     * 审核跑腿员认证：body 传 pass=true 通过、pass=false 驳回。
     */
    @Operation(operationId = "adminAuditRunner", summary = "审核跑腿员认证",
            description = "管理员审核跑腿员认证：pass=true 审核通过，pass=false 驳回。")
    @PutMapping("/{id}/cert")
    public Result<UserVO> audit(
                @Parameter(description = "跑腿员用户 ID", required = true, example = "4")
                @PathVariable("id") Long id,
                @RequestBody RunnerAuditRequest request) {
        Boolean pass = request == null ? null : request.getPass();
        return Result.ok(runnerAuditService.audit(id, pass));
    }
}
