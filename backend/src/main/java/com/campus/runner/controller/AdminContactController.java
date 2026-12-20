package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.Result;
import com.campus.runner.dto.ContactReplyRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.ContactMessageService;
import com.campus.runner.vo.ContactMessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员查看并回复发布方/接单方留言的接口，统一前缀 /api/admin/contact。
 */
@RestController
@RequestMapping("/api/admin/contact")
@RequiredArgsConstructor
@RequireRole({"ADMIN"})
@Tag(name = "管理员-联系消息", description = "管理员查看发布方/接单方留言并回复（需 ADMIN 角色）")
@SecurityRequirement(name = "BearerAuth")
public class AdminContactController {

    private final ContactMessageService contactMessageService;

    @Operation(operationId = "adminListContactMessages", summary = "联系管理员消息列表",
            description = "管理员分页查看发布方/接单方的留言，可按状态筛选（PENDING/REPLIED）；待回复优先展示。")
    @GetMapping("/list")
    public Result<PageResult<ContactMessageVO>> list(
            @Parameter(description = "处理状态筛选：PENDING 待回复、REPLIED 已回复；不传表示全部",
                    schema = @Schema(allowableValues = {"PENDING", "REPLIED"}))
            @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数，最大 100", example = "10")
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.ok(contactMessageService.listAdminMessages(status, pageNum, pageSize));
    }

    @Operation(operationId = "adminReplyContactMessage", summary = "回复联系消息",
            description = "管理员回复某条留言，保存回复人、回复时间并将状态置为 REPLIED；回复内容最多 500 字。")
    @PutMapping("/{id}/reply")
    public Result<ContactMessageVO> reply(
            @Parameter(description = "联系消息 ID", required = true, example = "1")
            @PathVariable("id") Long id,
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long adminId,
            @RequestBody ContactReplyRequest request) {
        return Result.ok(contactMessageService.reply(adminId, id, request));
    }
}
