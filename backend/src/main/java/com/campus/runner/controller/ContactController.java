package com.campus.runner.controller;

import com.campus.runner.annotation.RequireRole;
import com.campus.runner.common.Result;
import com.campus.runner.dto.ContactMessageCreateRequest;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.service.ContactMessageService;
import com.campus.runner.vo.ContactMessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 发布方/接单方联系管理员的接口，统一前缀 /api/contact。
 */
@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
@RequireRole({"USER", "RUNNER"})
@Tag(name = "联系管理员", description = "发布方与接单方联系管理员、查看自己的留言及管理员回复")
@SecurityRequirement(name = "BearerAuth")
public class ContactController {

    private final ContactMessageService contactMessageService;

    @Operation(operationId = "createContactMessage", summary = "联系管理员",
            description = "发布方或接单方可提交留言联系管理员；可传入 orderId 关联自己发布的订单或自己接的单，"
                    + "非参与者返回 403；不传 orderId 则发送一般咨询。留言最长 500 字。")
    @PostMapping
    public Result<ContactMessageVO> create(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @RequestBody ContactMessageCreateRequest request) {
        return Result.ok(contactMessageService.createMessage(userId, request));
    }

    @Operation(operationId = "listMyContactMessages", summary = "查看我的联系管理员记录",
            description = "返回当前登录用户自己的留言及管理员回复，按留言时间倒序；可用 orderId 筛选某订单的留言。")
    @GetMapping("/my")
    public Result<List<ContactMessageVO>> myMessages(
            @Parameter(hidden = true) @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId,
            @Parameter(description = "关联订单 ID，可选") @RequestParam(value = "orderId", required = false) Long orderId) {
        return Result.ok(contactMessageService.listMyMessages(userId, orderId));
    }
}
