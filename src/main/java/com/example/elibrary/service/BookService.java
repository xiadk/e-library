package com.example.elibrary.service;

import com.example.elibrary.common.PageResult;
import com.example.elibrary.domain.Book;
import com.example.elibrary.dto.BookQuery;
import com.example.elibrary.dto.BookSummary;

/**
 * 书籍查询业务接口。
 *
 * @author xiadk
 */
public interface BookService {

    /**
     * 按条件分页查询书籍。
     *
     * @param query 查询条件与分页参数
     * @return 分页结果
     */
    PageResult<BookSummary> list(BookQuery query);

    /**
     * 查询书籍详情。
     *
     * @param id 书籍 ID
     * @return 书籍实体
     */
    Book detail(Long id);
}
