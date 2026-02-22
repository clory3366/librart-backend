package com.library.repository;

import com.library.entity.Recommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    // 查询用户的推荐列表
    Page<Recommendation> findByUserId(Long userId, Pageable pageable);

    //查询用户的所有推荐列表（不分页）
    List<Recommendation> findByUserId(Long userId);
    // 查询用户特定算法的推荐
    List<Recommendation> findByUserIdAndAlgorithm(Long userId, String algorithm);

    // 删除用户的旧推荐
    void deleteByUserId(Long userId);
}
