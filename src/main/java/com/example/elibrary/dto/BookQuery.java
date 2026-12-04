package com.example.elibrary.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 书籍列表查询条件，同时承载分页参数。
 *
 * @author xiadk
 */
@Data
public class BookQuery {

    /** 书名关键字，模糊匹配。 */
    private String title;

    /** 作者关键字，模糊匹配。 */
    private String author;

    /** 图书分类，精确匹配。 */
    private String category;

    /** 页码，从 1 开始。 */
    @Min(value = 1, message = "pageNum 从 1 开始")
    private int pageNum = 1;

    /** 每页条数，上限 100，避免一次拉太多数据。 */
    @Min(value = 1, message = "pageSize 至少为 1")
    @Max(value = 100, message = "pageSize 不能超过 100")
    private int pageSize = 10;

    /**
     * 计算 SQL LIMIT 使用的偏移量。
     *
     * @return 当前页的起始行下标
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
