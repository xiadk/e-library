package com.example.elibrary.common;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 统一接口响应包装，code 与 HTTP 状态码保持一致。
 *
 * @param <T> 业务数据类型
 * @author xiadk
 */
@Data
@AllArgsConstructor
public class ApiResponse<T> {

    /** 状态码，成功为 200，失败时取错误码里的 HTTP 状态码。 */
    private int code;

    /** 提示信息。 */
    private String message;

    /** 业务数据，失败时为 null。 */
    private T data;

    /**
     * 构造一个无数据的成功响应。
     *
     * @return 成功响应
     */
    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(200, "OK", null);
    }

    /**
     * 构造一个带数据的成功响应。
     *
     * @param data 业务数据
     * @param <T>  业务数据类型
     * @return 成功响应
     */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, "OK", data);
    }

    /**
     * 使用错误码的默认提示构造失败响应。
     *
     * @param errorCode 业务错误码
     * @return 失败响应
     */
    public static ApiResponse<Void> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getMessage());
    }

    /**
     * 使用自定义提示构造失败响应。
     *
     * @param errorCode 业务错误码
     * @param message   错误提示
     * @return 失败响应
     */
    public static ApiResponse<Void> fail(ErrorCode errorCode, String message) {
        return new ApiResponse<>(errorCode.getHttpStatus(), message, null);
    }
}
