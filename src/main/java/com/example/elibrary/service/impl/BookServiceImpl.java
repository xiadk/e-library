package com.example.elibrary.service.impl;

import com.example.elibrary.common.BusinessException;
import com.example.elibrary.common.ErrorCode;
import com.example.elibrary.common.PageResult;
import com.example.elibrary.domain.Book;
import com.example.elibrary.dto.BookQuery;
import com.example.elibrary.dto.BookSummary;
import com.example.elibrary.mapper.BookMapper;
import com.example.elibrary.service.BookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 书籍查询业务实现，只读操作走只读事务。
 *
 * @author xiadk
 */
@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    /** 书籍数据访问对象。 */
    private final BookMapper bookMapper;

    /**
     * 构造函数注入书籍数据访问对象。
     *
     * @param bookMapper 书籍数据访问对象
     */
    public BookServiceImpl(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    /**
     * 按条件分页查询书籍，查列表和查总数各走一次 SQL。
     *
     * @param query 查询条件与分页参数
     * @return 分页结果
     */
    @Override
    public PageResult<BookSummary> list(BookQuery query) {
        List<BookSummary> books = bookMapper.selectByQuery(query);
        long total = bookMapper.countByQuery(query);
        return new PageResult<>(books, total, query.getPageNum(), query.getPageSize());
    }

    /**
     * 查询书籍详情，找不到时抛业务异常。
     *
     * @param id 书籍 ID
     * @return 书籍实体
     */
    @Override
    public Book detail(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
        }
        return book;
    }
}
