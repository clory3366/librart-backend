package com.library.repository;

import com.library.entity.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    // 查询用户对某本书的评分
    Optional<Rating> findByUserIdAndBookId(Long userId, Long bookId);

    // 查询图书的所有评分
    Page<Rating> findByBookId(Long bookId, Pageable pageable);

    // 查询用户的所有评分
    List<Rating> findByUserId(Long userId);

    // 检查用户是否已评分
    boolean existsByUserIdAndBookId(Long userId, Long bookId);
}
