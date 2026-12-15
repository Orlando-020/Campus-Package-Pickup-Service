package com.campus.runner.common;

/**
 * 业务异常。由业务层主动抛出，携带业务状态码和提示信息，交给全局异常处理器统一转换为 {@link Result}。
 */
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 业务状态码，建议使用 4xx（客户端问题）或 5xx（服务端问题）。
     */
    private final int code;

    /**
     * 使用默认 400 状态码构造业务异常。
     */
    public BizException(String message) {
        this(ResultCode.BAD_REQUEST.getCode(), message);
    }

    /**
     * 使用自定义状态码和提示信息构造业务异常。
     */
    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 使用预定义响应码构造业务异常。
     */
    public BizException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMessage());
    }

    /**
     * 使用预定义响应码和自定义提示信息构造业务异常。
     */
    public BizException(ResultCode resultCode, String message) {
        this(resultCode.getCode(), message);
    }

    public int getCode() {
        return code;
    }
}
