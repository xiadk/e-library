package com.example.elibrary.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务错误码，同时保存对应的 HTTP 状态码和默认提示。
 *
 * @author xiadk
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    /** 请求参数不合法。 */
    INVALID_PARAMETER(400, "请求参数不合法"),
    /** 书籍不存在。 */
    BOOK_NOT_FOUND(404, "书籍不存在"),
    /** 没有对应的借阅记录。 */
    BORROW_RECORD_NOT_FOUND(404, "没有对应的借阅记录"),
    /** 该书已无可用副本。 */
    NO_AVAILABLE_COPIES(409, "该书目前无可借副本"),
    /** 同一人重复借同一本书。 */
    ALREADY_BORROWED(409, "您已借阅该书，请先归还"),
    /** 重复归还。 */
    ALREADY_RETURNED(409, "该书已经归还"),
    /** 未预期的系统异常。 */
    INTERNAL_ERROR(500, "系统内部错误");

    /** HTTP 状态码，同时作为响应体里的 code。 */
    private final int httpStatus;

    /** 默认错误提示。 */
    private final String message;
}
