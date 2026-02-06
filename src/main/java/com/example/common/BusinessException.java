package com.example.common;

/**
 * 业务异常类
 * 用于抛出业务相关的异常，不记录堆栈信息以提高性能
 */
public class BusinessException extends RuntimeException {

    private ResponseCodeEnum codeEnum;

    private Integer code;

    private String message;

    /**
     * 使用错误码枚举构造异常
     */
    public BusinessException(ResponseCodeEnum codeEnum) {
        super(codeEnum.getMsg());
        this.codeEnum = codeEnum;
        this.code = codeEnum.getCode();
        this.message = codeEnum.getMsg();
    }

    /**
     * 使用错误码枚举和自定义消息构造异常
     */
    public BusinessException(ResponseCodeEnum codeEnum, String message) {
        super(message);
        this.codeEnum = codeEnum;
        this.code = codeEnum.getCode();
        this.message = message;
    }

    /**
     * 使用错误码和消息构造异常
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 使用消息和原因构造异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
    }

    /**
     * 使用消息构造异常
     */
    public BusinessException(String message) {
        super(message);
        this.message = message;
    }

    /**
     * 使用原因构造异常
     */
    public BusinessException(Throwable cause) {
        super(cause);
    }

    public ResponseCodeEnum getCodeEnum() {
        return codeEnum;
    }

    public Integer getCode() {
        return code != null ? code : (codeEnum != null ? codeEnum.getCode() : 500);
    }

    @Override
    public String getMessage() {
        return message != null ? message : (codeEnum != null ? codeEnum.getMsg() : super.getMessage());
    }

    /**
     * 重写fillInStackTrace，业务异常不需要堆栈信息，提高效率
     */
    @Override
    public Throwable fillInStackTrace() {
        return this;
    }
}

