package com.example.elibrary.domain;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 借阅记录，对应 borrow_record 表。归还时只改状态，不删除记录。
 *
 * @author xiadk
 */
@Data
public class BorrowRecord {

    /** 借阅记录主键 ID。 */
    private Long id;

    /** 所借书籍的 ID。 */
    private Long bookId;

    /** 读者标识，对应请求中的 memberId。 */
    private String memberId;

    /** 借出时间。 */
    private LocalDateTime borrowAt;

    /** 应还时间，借出时按借期计算后写死，后续改借期规则不影响老记录。 */
    private LocalDateTime dueAt;

    /** 实际归还时间，未归还时为 null。 */
    private LocalDateTime returnAt;

    /** 借阅状态。 */
    private BorrowStatus status;

    /**
     * 借阅状态枚举。
     *
     * @author xiadk
     */
    public enum BorrowStatus {
        /** 已借出、尚未归还。 */
        BORROWED,
        /** 已归还。 */
        RETURNED
    }
}
