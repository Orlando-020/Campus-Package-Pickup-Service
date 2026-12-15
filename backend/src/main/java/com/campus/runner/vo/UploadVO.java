package com.campus.runner.vo;

import lombok.Data;

/**
 * 图片上传结果。
 */
@Data
public class UploadVO {

    /**
     * 相对访问路径，例如 /uploads/xxx.png；用于保存到订单并交给前端展示。
     */
    private String url;

    /**
     * 当前请求域名下的完整访问地址，便于接口调用方直接访问。
     */
    private String fullUrl;

    /**
     * 服务端生成的唯一文件名。
     */
    private String fileName;

    /**
     * 上传时的原始文件名。
     */
    private String originalName;

    /**
     * 文件大小，单位字节。
     */
    private long size;

    /**
     * 服务端识别出的图片 MIME 类型。
     */
    private String contentType;
}
