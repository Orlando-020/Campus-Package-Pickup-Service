package com.campus.runner.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

/**
 * 开始配送请求，可携带配送时上传的送达照片 URL。
 */
@Data
public class DeliverOrderRequest {

    /**
     * 送达照片 URL，来自图片上传接口；选填。
     */
    @JsonAlias("delivery_photo")
    private String deliveryPhoto;
}
