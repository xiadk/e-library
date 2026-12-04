package com.example.elibrary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 借阅和归还接口的请求体，只需传读者标识。
 *
 * @author xiadk
 */
@Data
public class BorrowRequest {

    /** 读者标识，必填且不超过 64 个字符。 */
    @NotBlank(message = "memberId 不能为空")
    @Size(max = 64, message = "memberId 不能超过 64 个字符")
    private String memberId;
}
