package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 图片上传结果。
 */
@Data
@Schema(description = "图片上传结果")
public class UploadVO {

    /**
     * 相对访问路径，例如 /uploads/xxx.png；用于保存到订单并交给前端展示。
     */
    @Schema(description = "相对访问路径，保存到订单并交给前端展示", example = "/uploads/xxx.png")
    private String url;

    /**
     * 当前请求域名下的完整访问地址，便于接口调用方直接访问。
     */
    @Schema(description = "当前请求域名下的完整访问地址", example = "http://localhost:8080/uploads/xxx.png")
    private String fullUrl;

    /**
     * 服务端生成的唯一文件名。
     */
    @Schema(description = "服务端生成的唯一文件名", example = "4f3c2a1b9d8e4f7a.png")
    private String fileName;

    /**
     * 上传时的原始文件名。
     */
    @Schema(description = "上传时的原始文件名", example = "avatar.png")
    private String originalName;

    /**
     * 文件大小，单位字节。
     */
    @Schema(description = "文件大小，单位字节", example = "20480")
    private long size;

    /**
     * 服务端识别出的图片 MIME 类型。
     */
    @Schema(description = "服务端识别出的图片 MIME 类型", example = "image/png")
    private String contentType;
}
