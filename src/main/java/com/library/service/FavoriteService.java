package com.library.service;

import com.library.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 收藏服务接口
 */
public interface FavoriteService {

    /**
     * 添加收藏
     */
    Favorite addFavorite(Long userId, Long bookId);

    /**
     * 取消收藏
     */
    void removeFavorite(Long userId, Long bookId);

    /**
     * 获取用户的收藏列表
     */
    Page<Favorite> getUserFavorites(Long userId, Pageable pageable);

    /**
     * 检查是否已收藏
     */
    boolean isFavorite(Long userId, Long bookId);
}
