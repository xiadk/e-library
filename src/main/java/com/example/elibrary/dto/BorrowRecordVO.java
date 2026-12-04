package com.example.elibrary.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 借阅记录的接口返回对象，带书名等冗余字段，省得前端再查一次书。
 *
 * @author xiadk
 */
@Data
public class BorrowRecordVO {

    /** 借阅记录 ID。 */
    private Long id;

    /** 书籍 ID。 */
    private Long bookId;

    /** 书名。 */
    private String bookTitle;

    /** 作者。 */
    private String bookAuthor;

    /** 读者标识。 */
    private String memberId;

    /** 借出时间。 */
    private LocalDateTime borrowAt;

    /** 应还时间。 */
    private LocalDateTime dueAt;

    /** 实际归还时间，未归还时为 null。 */
    private LocalDateTime returnAt;

    /** 借阅状态，取枚举名：BORROWED 或 RETURNED。 */
    private String status;

    /** 是否已逾期，查询时按当前时间和应还时间现算。 */
    private boolean overdue;
}
