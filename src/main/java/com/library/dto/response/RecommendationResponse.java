package com.library.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 推荐响应DTO
 */
@Data
public class RecommendationResponse {

    // 推荐记录ID
    private Long id;

    // 图书基本信息
    private Long bookId;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String coverUrl;
    private String description;

    // 图书分类信息
    private Long categoryId;
    private String categoryName;

    // 图书统计信息
    private BigDecimal ratingAvg;      // 平均评分
    private Integer ratingCount;        // 评分人数
    private Integer borrowCount;        // 借阅次数
    private Integer availableQuantity;  // 可借数量

    // 推荐相关信息
    private BigDecimal score;          // 推荐分数(0-1之间)
    private String reason;             // 推荐理由
    private String algorithm;          // 推荐算法名称

    // 用户相关信息
    private Boolean isFavorite;        // 当前用户是否收藏
    private Integer userRating;        // 当前用户的评分

    // 时间信息
    private LocalDateTime recommendTime;  // 推荐时间
}
