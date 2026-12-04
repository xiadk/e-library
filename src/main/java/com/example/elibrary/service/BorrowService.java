package com.example.elibrary.service;

import com.example.elibrary.dto.BorrowRecordVO;

import java.util.List;

/**
 * 借阅业务接口。
 *
 * @author xiadk
 */
public interface BorrowService {

    /**
     * 借阅一本书。
     *
     * @param bookId   书籍 ID
     * @param memberId 读者标识
     * @return 新建的借阅记录
     */
    BorrowRecordVO borrow(Long bookId, String memberId);

    /**
     * 归还一本书。
     *
     * @param bookId   书籍 ID
     * @param memberId 读者标识
     */
    void returnBook(Long bookId, String memberId);

    /**
     * 查询某人当前在借的书。
     *
     * @param memberId 读者标识
     * @return 在借记录列表
     */
    List<BorrowRecordVO> listBorrowed(String memberId);
}
