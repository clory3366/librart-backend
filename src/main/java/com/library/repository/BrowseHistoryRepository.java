package com.library.repository;

import com.library.entity.BrowseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BrowseHistoryRepository extends JpaRepository<BrowseHistory, Long> {

    // 查询用户的浏览历史
    Page<BrowseHistory> findByUserId(Long userId, Pageable pageable);

    // 查询用户最近浏览
    List<BrowseHistory> findByUserIdOrderByBrowseDateDesc(Long userId, Pageable pageable);
}
