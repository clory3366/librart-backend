package com.library.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 图书响应DTO
 */
@Data
public class BookResponse {

    private Long id;

    private String isbn;

    private String title;

    private String author;

    private String publisher;

    private LocalDate publishDate;

    private String description;

    private String coverUrl;

    private Long categoryId;

    private String categoryName;

    private BigDecimal price;

    private Integer totalQuantity;

    private Integer availableQuantity;

    private Integer borrowCount;

    private BigDecimal ratingAvg;

    private Integer ratingCount;

    private Integer status;

    private LocalDateTime createdAt;
}
