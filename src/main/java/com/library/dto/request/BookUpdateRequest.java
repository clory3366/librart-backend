package com.library.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 更新图书请求DTO
 */
@Data
public class BookUpdateRequest {

    private String title;

    private String author;

    private String publisher;

    private LocalDate publishDate;

    private String description;

    private String coverUrl;

    private Long categoryId;

    private BigDecimal price;
}
