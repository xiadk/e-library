package com.example.elibrary.controller;

import com.example.elibrary.common.ApiResponse;
import com.example.elibrary.common.PageResult;
import com.example.elibrary.domain.Book;
import com.example.elibrary.dto.BookQuery;
import com.example.elibrary.dto.BookSummary;
import com.example.elibrary.dto.BorrowRecordVO;
import com.example.elibrary.dto.BorrowRequest;
import com.example.elibrary.service.BookService;
import com.example.elibrary.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 书籍相关接口：列表、详情、借阅和归还。
 *
 * @author xiadk
 */
@Validated
@RestController
@RequestMapping("/api/books")
public class BookController {

    /** 书籍查询业务对象。 */
    private final BookService bookService;

    /** 借阅业务对象。 */
    private final BorrowService borrowService;

    /**
     * 构造函数注入两个业务对象。
     *
     * @param bookService   书籍查询业务对象
     * @param borrowService 借阅业务对象
     */
    public BookController(BookService bookService, BorrowService borrowService) {
        this.bookService = bookService;
        this.borrowService = borrowService;
    }

    /**
     * 按条件分页查询书籍。
     *
     * @param query 查询条件与分页参数
     * @return 分页结果
     */
    @GetMapping
    public ApiResponse<PageResult<BookSummary>> list(@Valid BookQuery query) {
        return ApiResponse.ok(bookService.list(query));
    }

    /**
     * 查询书籍详情。
     *
     * @param id 书籍 ID
     * @return 书籍详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Book> detail(@PathVariable Long id) {
        return ApiResponse.ok(bookService.detail(id));
    }

    /**
     * 借阅一本书。
     *
     * @param id      书籍 ID
     * @param request 借阅请求，含读者标识
     * @return 新建的借阅记录
     */
    @PostMapping("/{id}/borrow")
    public ApiResponse<BorrowRecordVO> borrow(@PathVariable Long id,
                                              @Valid @RequestBody BorrowRequest request) {
        return ApiResponse.ok(borrowService.borrow(id, request.getMemberId()));
    }

    /**
     * 归还一本书。
     *
     * @param id      书籍 ID
     * @param request 归还请求，含读者标识
     * @return 成功响应
     */
    @PostMapping("/{id}/return")
    public ApiResponse<Void> returnBook(@PathVariable Long id,
                                        @Valid @RequestBody BorrowRequest request) {
        borrowService.returnBook(id, request.getMemberId());
        return ApiResponse.ok();
    }
}
