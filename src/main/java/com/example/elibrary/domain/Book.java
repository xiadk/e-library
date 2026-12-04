package com.example.elibrary.domain;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 书籍实体，对应 book 表。
 *
 * @author xiadk
 */
@Data
public class Book {

    /** 书籍主键 ID。 */
    private Long id;

    /** 国际标准书号，建表时加了唯一约束。 */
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

    /** 内容简介，只在详情接口返回。 */
    private String description;

    /** 馆藏总副本数。 */
    private Integer totalCopies;

    /** 当前可借副本数。 */
    private Integer availableCopies;

    /** 记录创建时间。 */
    private LocalDateTime createdAt;

    /** 记录最后更新时间。 */
    private LocalDateTime updatedAt;
}
