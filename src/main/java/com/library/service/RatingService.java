package com.library.service;

import com.library.entity.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 评分服务接口
 */
public interface RatingService {

    /**
     * 用户评分
     */
    Rating rateBook(Long userId, Long bookId, Integer score, String comment);

    /**
     * 更新评分
     */
    Rating updateRating(Long ratingId, Integer score, String comment);

    /**
     * 删除评分
     */
    void deleteRating(Long ratingId);

    /**
     * 获取图书的评分列表
     */
    Page<Rating> getBookRatings(Long bookId, Pageable pageable);

    /**
     * 获取用户的评分列表
     */
    Page<Rating> getUserRatings(Long userId, Pageable pageable);

    /**
     * 检查用户是否已评分
     */
    boolean hasRated(Long userId, Long bookId);
}
