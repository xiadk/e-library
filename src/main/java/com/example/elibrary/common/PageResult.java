package com.example.elibrary.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 分页结果包装，携带当前页数据和总数。
 *
 * @param <T> 每页元素的类型
 * @author xiadk
 */
@Data
@AllArgsConstructor
public class PageResult<T> {

    /** 当前页的数据列表。 */
    private List<T> list;

    /** 符合查询条件的总条数。 */
    private long total;

    /** 当前页码，从 1 开始。 */
    private int pageNum;

    /** 每页条数。 */
    private int pageSize;
}
