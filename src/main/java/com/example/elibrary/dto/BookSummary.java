package com.example.elibrary.dto;

import lombok.Data;

/**
 * 书籍列表项，相比实体去掉了简介和时间字段。
 *
 * @author xiadk
 */
@Data
public class BookSummary {

    /** 书籍主键 ID。 */
    private Long id;

    /** 国际标准书号。 */
    private String isbn;

    /** 书名。 */
    private String title;

    /** 作者。 */
    private String author;

    /** 出版社。 */
    private String publisher;

    /** 出版年份。 */
    private Integer publishYear;

    /** 图书分类。 */
    private String category;

    /** 馆藏总副本数。 */
    private Integer totalCopies;

    /** 当前可借副本数。 */
    private Integer availableCopies;
}
