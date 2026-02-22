package com.library.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 借阅请求DTO
 */
@Data
public class BorrowRequest {

    @NotNull(message = "图书ID不能为空")
    @JsonProperty("bookId")  // 显式指定JSON字段名
    private Long bookId;

    @JsonProperty("borrowDays")
    private Integer borrowDays = 30;  // 借阅天数，默认30天
}
