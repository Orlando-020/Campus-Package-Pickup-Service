package com.campus.runner.service;

import com.campus.runner.vo.UploadVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图片上传服务。
 */
public interface UploadService {

    /**
     * 校验并保存上传图片，返回可访问 URL。
     */
    UploadVO uploadImage(MultipartFile file);
}
