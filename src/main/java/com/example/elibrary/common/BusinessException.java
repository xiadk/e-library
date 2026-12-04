package com.example.elibrary.common;

import lombok.Getter;

/**
 * 业务异常，抛出后由全局异常处理器转成统一响应，并触发事务回滚。
 *
 * @author xiadk
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 对应的业务错误码。 */
    private final ErrorCode errorCode;

    /**
     * 使用错误码自带的默认提示构造异常。
     *
     * @param errorCode 业务错误码
     */
    public BusinessException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMessage());
    }

    /**
     * 使用自定义提示构造异常。
     *
     * @param errorCode 业务错误码
     * @param message   返回给调用方的错误提示
     */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
