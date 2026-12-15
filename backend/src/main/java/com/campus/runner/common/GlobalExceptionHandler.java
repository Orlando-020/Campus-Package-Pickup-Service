package com.campus.runner.common;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

/**
 * 全局异常处理器：把业务异常和未预期异常统一转换为 {@link Result}，
 * 并让 HTTP 状态码与响应体中的 code 保持一致。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常，保留异常自带的 code 和 message。
     */
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException exception, HttpServletResponse response) {
        log.warn("业务异常: code={}, message={}", exception.getCode(), exception.getMessage());
        HttpStatus httpStatus = HttpStatus.resolve(exception.getCode());
        if (httpStatus == null) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        } else {
            response.setStatus(httpStatus.value());
        }
        return Result.fail(exception.getCode(), exception.getMessage());
    }

    /**
     * 请求体缺失或 JSON 格式错误时返回 400，而不是落到通用异常返回 500。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleMessageNotReadable(HttpMessageNotReadableException exception,
                                                  HttpServletResponse response) {
        log.warn("请求体解析失败: {}", exception.getMessage());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        return Result.fail(ResultCode.BAD_REQUEST.getCode(), "请求体格式错误");
    }

    /**
     * 请求方法不被接口支持时返回 405。
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException exception,
                                                 HttpServletResponse response) {
        log.warn("请求方法不支持: {}", exception.getMethod());
        response.setStatus(HttpStatus.METHOD_NOT_ALLOWED.value());
        return Result.fail(ResultCode.METHOD_NOT_ALLOWED);
    }

    /**
     * 上传文件超过配置大小时返回 400。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleMaxUploadSize(MaxUploadSizeExceededException exception,
                                            HttpServletResponse response) {
        log.warn("上传文件过大: {}", exception.getMessage());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        return Result.fail(ResultCode.BAD_REQUEST.getCode(), "图片大小不能超过 5MB");
    }

    /**
     * multipart 请求中缺少 file 字段时返回 400。
     */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public Result<Void> handleMissingUploadPart(Exception exception,
                                                HttpServletResponse response) {
        log.warn("上传文件字段缺失: {}", exception.getMessage());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        return Result.fail(ResultCode.BAD_REQUEST.getCode(), "请选择要上传的图片");
    }

    /**
     * 非 multipart 请求或 multipart 解析失败时返回 400。
     */
    @ExceptionHandler(MultipartException.class)
    public Result<Void> handleMultipartException(MultipartException exception,
                                                 HttpServletResponse response) {
        log.warn("multipart 请求解析失败: {}", exception.getMessage());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        return Result.fail(ResultCode.BAD_REQUEST.getCode(), "上传请求格式错误，请使用 multipart/form-data");
    }

    /**
     * 兜底处理未预期异常，记录日志但不向客户端暴露异常细节。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception exception, HttpServletResponse response) {
        log.error("系统异常", exception);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return Result.fail(ResultCode.INTERNAL_ERROR);
    }
}
