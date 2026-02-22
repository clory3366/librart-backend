package com.library.service.impl;

import com.library.entity.BrowseHistory;
import com.library.repository.BookRepository;
import com.library.repository.BrowseHistoryRepository;
import com.library.service.BrowseHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 浏览历史服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BrowseHistoryServiceImpl implements BrowseHistoryService {

    private final BrowseHistoryRepository browseHistoryRepository;
    private final BookRepository bookRepository;

    @Override
    public void recordBrowse(Long userId, Long bookId) {
        // 验证图书是否存在
        if (!bookRepository.existsById(bookId)) {
            log.warn("记录浏览历史失败：图书不存在 bookId={}", bookId);
            return;
        }

        try {
            // 创建浏览记录
            BrowseHistory browseHistory = new BrowseHistory();
            browseHistory.setUserId(userId);
            browseHistory.setBookId(bookId);

            browseHistoryRepository.save(browseHistory);
            log.info("记录浏览历史成功：userId={}, bookId={}", userId, bookId);
        } catch (Exception e) {
            log.error("记录浏览历史失败：userId={}, bookId={}", userId, bookId, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrowseHistory> getUserBrowseHistory(Long userId, Pageable pageable) {
        return browseHistoryRepository.findByUserId(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrowseHistory> getRecentBrowseHistory(Long userId, int limit) {
        PageRequest pageRequest = PageRequest.of(0, limit);
        return browseHistoryRepository.findByUserIdOrderByBrowseDateDesc(userId, pageRequest);
    }

    @Override
    public void clearUserBrowseHistory(Long userId) {
        List<BrowseHistory> histories = browseHistoryRepository
                .findByUserIdOrderByBrowseDateDesc(userId, PageRequest.of(0, Integer.MAX_VALUE));
        browseHistoryRepository.deleteAll(histories);
        log.info("清空用户浏览历史成功：userId={}, count={}", userId, histories.size());
    }
}
