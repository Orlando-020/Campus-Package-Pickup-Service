package com.campus.runner.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 API 响应结果。
 *
 * @param <T> 业务数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /**
     * 响应状态码，取值参考 {@link ResultCode}。
     */
    private Integer code;

    /**
     * 响应提示信息。
     */
    private String message;

    /**
     * 业务数据，无数据时为 null。
     */
    private T data;

    /**
     * 构造无数据的成功响应。
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 构造带数据的成功响应。
     */
    public static <T> Result<T> success(T data) {
        return success(ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 构造带自定义提示信息和数据的成功响应。
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 根据预定义响应码构造失败响应。
     */
    public static <T> Result<T> error(ResultCode resultCode) {
        return error(resultCode, resultCode.getMessage());
    }

    /**
     * 使用预定义响应码和自定义提示信息构造失败响应。
     */
    public static <T> Result<T> error(ResultCode resultCode, String message) {
        return error(resultCode.getCode(), message);
    }

    /**
     * 使用自定义状态码和提示信息构造失败响应，data 固定为 null。
     */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
