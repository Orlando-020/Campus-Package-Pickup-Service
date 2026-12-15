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
     * 构造无数据的成功响应（code=200）。
     */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /**
     * 构造带数据的成功响应（code=200）。
     */
    public static <T> Result<T> ok(T data) {
        return ok(ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 构造带自定义提示信息和数据的成功响应（code=200）。
     */
    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 构造默认失败响应（code=500，data=null）。
     */
    public static <T> Result<T> fail() {
        return fail(ResultCode.INTERNAL_ERROR);
    }

    /**
     * 构造使用默认 500 状态码和自定义提示信息的失败响应。
     */
    public static <T> Result<T> fail(String message) {
        return fail(ResultCode.INTERNAL_ERROR, message);
    }

    /**
     * 使用自定义状态码和提示信息构造失败响应，data 固定为 null。
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 根据预定义响应码构造失败响应。
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode, resultCode.getMessage());
    }

    /**
     * 使用预定义响应码和自定义提示信息构造失败响应。
     */
    public static <T> Result<T> fail(ResultCode resultCode, String message) {
        return fail(resultCode.getCode(), message);
    }
}
