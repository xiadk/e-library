package com.example.elibrary.controller;

import com.example.elibrary.common.ApiResponse;
import com.example.elibrary.dto.BorrowRecordVO;
import com.example.elibrary.service.BorrowService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 读者维度的借阅列表接口。
 *
 * @author xiadk
 */
@RestController
@RequestMapping("/api/members/{memberId}/borrows")
public class BorrowController {

    /** 借阅业务对象。 */
    private final BorrowService borrowService;

    /**
     * 构造函数注入借阅业务对象。
     *
     * @param borrowService 借阅业务对象
     */
    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    /**
     * 查询指定读者当前在借的书。
     *
     * @param memberId 读者标识
     * @return 在借记录列表
     */
    @GetMapping
    public ApiResponse<List<BorrowRecordVO>> listBorrowed(@PathVariable String memberId) {
        return ApiResponse.ok(borrowService.listBorrowed(memberId));
    }
}
