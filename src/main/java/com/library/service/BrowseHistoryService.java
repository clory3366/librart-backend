package com.library.service;

import com.library.entity.BrowseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 浏览历史服务接口
 */
public interface BrowseHistoryService {

    /**
     * 记录用户浏览图书
     * @param userId 用户ID
     * @param bookId 图书ID
     */
    void recordBrowse(Long userId, Long bookId);

    /**
     * 获取用户浏览历史（分页）
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 浏览历史分页
     */
    Page<BrowseHistory> getUserBrowseHistory(Long userId, Pageable pageable);

    /**
     * 获取用户最近浏览的图书
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 浏览历史列表
     */
    List<BrowseHistory> getRecentBrowseHistory(Long userId, int limit);

    /**
     * 清空用户浏览历史
     * @param userId 用户ID
     */
    void clearUserBrowseHistory(Long userId);
}
