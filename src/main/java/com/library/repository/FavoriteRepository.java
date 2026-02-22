package com.library.repository;

import com.library.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // 查询用户的收藏
    Page<Favorite> findByUserId(Long userId, Pageable pageable);

    // 查询用户是否收藏了某本书
    Optional<Favorite> findByUserIdAndBookId(Long userId, Long bookId);

    // 检查是否已收藏
    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    // 删除收藏
    void deleteByUserIdAndBookId(Long userId, Long bookId);
}
