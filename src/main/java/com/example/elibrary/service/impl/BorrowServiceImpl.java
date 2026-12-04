package com.example.elibrary.service.impl;

import com.example.elibrary.common.BusinessException;
import com.example.elibrary.common.ErrorCode;
import com.example.elibrary.domain.Book;
import com.example.elibrary.domain.BorrowRecord;
import com.example.elibrary.domain.BorrowRecord.BorrowStatus;
import com.example.elibrary.dto.BorrowRecordVO;
import com.example.elibrary.mapper.BookMapper;
import com.example.elibrary.mapper.BorrowRecordMapper;
import com.example.elibrary.service.BorrowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 借阅业务实现
 *
 * @author xiadk
 */
@Service
@Transactional(readOnly = true)
public class BorrowServiceImpl implements BorrowService {

    /** 借期天数，借出时按这个天数计算应还时间。 */
    private static final int LOAN_PERIOD_DAYS = 14;

    /** 书籍数据访问对象。 */
    private final BookMapper bookMapper;

    /** 借阅记录数据访问对象。 */
    private final BorrowRecordMapper borrowRecordMapper;

    /**
     * 构造函数注入两个数据访问对象。
     *
     * @param bookMapper         书籍数据访问对象
     * @param borrowRecordMapper 借阅记录数据访问对象
     */
    public BorrowServiceImpl(BookMapper bookMapper, BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    /**
     * 借阅一本书：锁书籍行、查重、扣库存、写借阅记录。
     *
     * @param bookId   书籍 ID
     * @param memberId 读者标识
     * @return 新建的借阅记录
     */
    @Override
    @Transactional
    public BorrowRecordVO borrow(Long bookId, String memberId) {
        // 检查书籍是否存在
        Book book = bookMapper.selectByIdForUpdate(bookId);
        if (book == null) {
            throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
        }

        //检查是否已经借阅
        if (borrowRecordMapper.selectActiveByBookAndMember(bookId, memberId) != null) {
            throw new BusinessException(ErrorCode.ALREADY_BORROWED);
        }

        //更新数据库存
        if (bookMapper.decreaseAvailable(bookId) == 0) {
            throw new BusinessException(ErrorCode.NO_AVAILABLE_COPIES);
        }

        LocalDateTime now = LocalDateTime.now();
        BorrowRecord record = new BorrowRecord();
        record.setBookId(bookId);
        record.setMemberId(memberId);
        record.setBorrowAt(now);
        record.setDueAt(now.plusDays(LOAN_PERIOD_DAYS));
        record.setStatus(BorrowStatus.BORROWED);
        borrowRecordMapper.insert(record);

        return toVO(record, book);
    }

    /**
     * 归还一本书：查询最新借阅记录并校验状态，改状态并恢复库存。
     *
     * @param bookId   书籍 ID
     * @param memberId 读者标识
     */
    @Override
    @Transactional
    public void returnBook(Long bookId, String memberId) {
        // 校验查阅记录是否存在
        BorrowRecord latest = borrowRecordMapper.selectLatestByBookAndMember(bookId, memberId);
        if (latest == null) {
            throw new BusinessException(ErrorCode.BORROW_RECORD_NOT_FOUND);
        }
        //校验是否已经归还
        if (latest.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessException(ErrorCode.ALREADY_RETURNED);
        }
        // 更新借阅状态 和归还时间
        if (borrowRecordMapper.markReturned(latest.getId()) == 0) {
            throw new BusinessException(ErrorCode.ALREADY_RETURNED);
        }
        //增加书籍副本库存
        if (bookMapper.increaseAvailable(bookId) == 0) {
            throw new IllegalStateException("库存数据不一致，bookId=" + bookId);
        }
    }

    /**
     * 查询在借列表
     *
     * @param memberId 读者标识
     * @return 在借记录列表
     */
    @Override
    public List<BorrowRecordVO> listBorrowed(String memberId) {
        LocalDateTime now = LocalDateTime.now();
        return borrowRecordMapper.selectByMember(memberId, true).stream()
                .map(vo -> {
                    vo.setOverdue(vo.getReturnAt() == null && now.isAfter(vo.getDueAt()));
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     *
     * @param record 借阅记录
     * @param book   所借书籍
     * @return 借阅记录视图对象
     */
    private BorrowRecordVO toVO(BorrowRecord record, Book book) {
        BorrowRecordVO vo = new BorrowRecordVO();
        vo.setId(record.getId());
        vo.setBookId(record.getBookId());
        vo.setBookTitle(book.getTitle());
        vo.setBookAuthor(book.getAuthor());
        vo.setMemberId(record.getMemberId());
        vo.setBorrowAt(record.getBorrowAt());
        vo.setDueAt(record.getDueAt());
        vo.setReturnAt(record.getReturnAt());
        vo.setStatus(record.getStatus().name());
        return vo;
    }
}
