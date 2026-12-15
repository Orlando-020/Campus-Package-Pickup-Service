package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.dto.RunnerAuditRequest;
import com.campus.runner.service.RunnerAuditService;
import com.campus.runner.vo.UserVO;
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
public class RunnerAuditController {

    private final RunnerAuditService runnerAuditService;

    /**
     * 待审核跑腿员列表（cert_status=1），按更新时间升序。
     */
    @GetMapping("/pending")
    public Result<List<UserVO>> pending() {
        return Result.ok(runnerAuditService.listPending());
    }

    /**
     * 审核跑腿员认证：body 传 pass=true 通过、pass=false 驳回。
     */
    @PutMapping("/{id}/cert")
    public Result<UserVO> audit(@PathVariable("id") Long id,
                                @RequestBody RunnerAuditRequest request) {
        Boolean pass = request == null ? null : request.getPass();
        return Result.ok(runnerAuditService.audit(id, pass));
    }
}
