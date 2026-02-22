package com.library.service.impl;

import com.library.entity.Favorite;
import com.library.repository.BookRepository;
import com.library.repository.FavoriteRepository;
import com.library.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 收藏服务实现类
 */
@Service
@RequiredArgsConstructor
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final BookRepository bookRepository;

    @Override
    public Favorite addFavorite(Long userId, Long bookId) {
        // 检查图书是否存在
        if (!bookRepository.existsById(bookId)) {
            throw new RuntimeException("图书不存在");
        }

        // 检查是否已收藏
        if (isFavorite(userId, bookId)) {
            throw new RuntimeException("已经收藏过该图书");
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setBookId(bookId);

        return favoriteRepository.save(favorite);
    }

    @Override
    public void removeFavorite(Long userId, Long bookId) {
        favoriteRepository.deleteByUserIdAndBookId(userId, bookId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Favorite> getUserFavorites(Long userId, Pageable pageable) {
        return favoriteRepository.findByUserId(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(Long userId, Long bookId) {
        return favoriteRepository.existsByUserIdAndBookId(userId, bookId);
    }
}
