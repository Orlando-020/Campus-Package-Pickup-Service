package com.campus.runner.controller;

import com.campus.runner.common.Result;
import com.campus.runner.service.UploadService;
import com.campus.runner.vo.UploadVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * 图片上传接口，统一前缀 /api/upload。上传接口需要登录，但不限制具体角色。
 */
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
@Tag(name = "文件上传", description = "图片上传与访问地址生成")
@SecurityRequirement(name = "BearerAuth")
public class UploadController {

    private final UploadService uploadService;

    /**
     * 上传一张图片，multipart 字段名为 file。
     * 保存成功后返回相对路径 url、完整地址 fullUrl 以及文件元数据。
     */
    @Operation(operationId = "uploadImage", summary = "上传图片",
            description = "使用 multipart/form-data 上传图片，字段名为 file；支持 JPG/PNG/GIF/WebP，单张最大 5MB。"
                    + "成功后返回相对路径 url、完整地址 fullUrl 以及文件元数据。")
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<UploadVO> uploadImage(
            @Parameter(description = "图片文件，字段名 file；支持 JPG/PNG/GIF/WebP，最大 5MB", required = true)
            @RequestParam("file") MultipartFile file) {
        UploadVO vo = uploadService.uploadImage(file);
        vo.setFullUrl(ServletUriComponentsBuilder.fromCurrentContextPath().path(vo.getUrl()).toUriString());
        return Result.ok(vo);
    }
}
