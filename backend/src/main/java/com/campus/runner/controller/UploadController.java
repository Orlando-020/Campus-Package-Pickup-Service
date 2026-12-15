package com.campus.runner.controller;

import com.campus.runner.common.Result;
import com.campus.runner.service.UploadService;
import com.campus.runner.vo.UploadVO;
import lombok.RequiredArgsConstructor;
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
public class UploadController {

    private final UploadService uploadService;

    /**
     * 上传一张图片，multipart 字段名为 file。
     * 保存成功后返回相对路径 url、完整地址 fullUrl 以及文件元数据。
     */
    @PostMapping("/image")
    public Result<UploadVO> uploadImage(@RequestParam("file") MultipartFile file) {
        UploadVO vo = uploadService.uploadImage(file);
        vo.setFullUrl(ServletUriComponentsBuilder.fromCurrentContextPath().path(vo.getUrl()).toUriString());
        return Result.ok(vo);
    }
}
