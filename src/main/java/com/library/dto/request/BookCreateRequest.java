package com.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 创建图书请求DTO
 */
@Data
public class BookCreateRequest {

    @NotBlank(message = "ISBN不能为空")
    private String isbn;

    @NotBlank(message = "书名不能为空")
    private String title;

    @NotBlank(message = "作者不能为空")
    private String author;

    private String publisher;

    private LocalDate publishDate;

    private String description;

    private String coverUrl;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    private BigDecimal price;

    @NotNull(message = "图书数量不能为空")
    private Integer totalQuantity;
}
