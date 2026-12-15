package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 开始配送请求，可携带配送时上传的送达照片 URL。
 */
@Data
@Schema(description = "开始配送请求，可选携带送达照片 URL")
public class DeliverOrderRequest {

    /**
     * 送达照片 URL，来自图片上传接口；选填。
     */
    @Schema(description = "送达照片 URL，来自图片上传接口；选填", example = "/uploads/delivery.png")
    @JsonAlias("delivery_photo")
    private String deliveryPhoto;
}
