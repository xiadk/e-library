package com.example.elibrary.mapper;

import com.example.elibrary.domain.Book;
import com.example.elibrary.dto.BookQuery;
import com.example.elibrary.dto.BookSummary;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 书籍表的数据访问接口，SQL 在 resources/mapper/BookMapper.xml。
 *
 * @author xiadk
 */
public interface BookMapper {

    /**
     * 按条件分页查询书籍列表。
     *
     * @param query 查询条件与分页参数
     * @return 当前页的书籍摘要列表
     */
    List<BookSummary> selectByQuery(BookQuery query);

    /**
     * 统计符合查询条件的书籍总数。
     *
     * @param query 查询条件
     * @return 符合条件的总条数
     */
    long countByQuery(BookQuery query);

    /**
     * 按主键查询书籍。
     *
     * @param id 书籍 ID
     * @return 书籍实体，不存在时返回 null
     */
    Book selectById(@Param("id") Long id);

    /**
     * 按主键查询书籍并加排他锁，供借阅事务内串行化同一本书的请求。
     *
     * @param id 书籍 ID
     * @return 书籍实体，不存在时返回 null
     */
    Book selectByIdForUpdate(@Param("id") Long id);

    /**
     * 原子扣减可借副本数，仅当库存大于 0 时才更新。
     *
     * @param bookId 书籍 ID
     * @return 影响行数，0 表示库存不足
     */
    int decreaseAvailable(@Param("bookId") Long bookId);

    /**
     * 原子归还副本，仅当可借数小于总数时才更新。
     *
     * @param bookId 书籍 ID
     * @return 影响行数，0 表示库存数据异常
     */
    int increaseAvailable(@Param("bookId") Long bookId);
}
