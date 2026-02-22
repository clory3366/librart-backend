package com.library.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.RoundingMode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/*图书实体类*/
@Entity
@Table(name = "book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*ISBN编号*/
    @Column(unique = true, length = 20)
    private String isbn;

    /*书名*/
    @NotBlank(message = "书名不能为空")
    @Column(nullable = false, length = 200)
    private String title;

    /*作者*/
    @Column(length = 100)
    private String author;

    /*出版社*/
    @Column(length = 100)
    private String publisher;

    /*出版日期*/
    @Column(name = "publish_date")
    private LocalDate publishDate;

    /*语言*/
    @Column(length = 20)
    private String language;

    /*页数*/
    @Column(name = "page_count")
    private Integer pageCount;

    /*价格*/
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    /*分类*/
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @JsonIgnore
    private Category category;

    /*图书标签*/
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "book_tag",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @JsonIgnore
    private Set<Tag> tags = new HashSet<>();

    /*封面图片URL*/
    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    /*图书简介*/
    @Column(columnDefinition = "TEXT")
    private String description;

    /*总数量*/
    @Min(value = 0, message = "总数量不能小于0")
    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity = 0;

    /*可借数量*/
    @Min(value = 0, message = "可借数量不能小于0")
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity = 0;

    /*借阅次数*/
    @Column(name = "borrow_count")
    private Integer borrowCount = 0;

    /*平均评分*/
    @Column(name = "rating_avg", precision = 3, scale = 2)
    private BigDecimal ratingAvg;

    /*评分人数*/
    @Column(name = "rating_count")
    private Integer ratingCount = 0;

    /*状态：0-下架 1-上架*/
    @Column(nullable = false)
    private Integer status = 1;

    /*创建时间*/
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /*更新时间*/
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /*判断图书是否可借*/
    public boolean isAvailable() {
        return status == 1 && availableQuantity != null && availableQuantity > 0;
    }

    /*借出一本*/
    public void borrowOne() {
        if (availableQuantity != null && availableQuantity > 0) {
            availableQuantity--;
            if (borrowCount == null) {
                borrowCount = 0;
            }
            borrowCount++;
        }
    }

    /*归还一本*/
    public void returnOne() {
        if (availableQuantity != null && totalQuantity != null && availableQuantity < totalQuantity) {
            availableQuantity++;
        }
    }

    /*更新评分*/
    public void updateRating(int newScore) {
        if (ratingCount == null) {
            ratingCount = 0;
        }
        if (ratingAvg == null) {
            ratingAvg = BigDecimal.ZERO;
        }

        // 计算新的平均分
        BigDecimal totalScore = ratingAvg.multiply(BigDecimal.valueOf(ratingCount));
        totalScore = totalScore.add(BigDecimal.valueOf(newScore));
        ratingCount++;
        ratingAvg = totalScore.divide(BigDecimal.valueOf(ratingCount), 2, RoundingMode.HALF_UP);
    }
}
