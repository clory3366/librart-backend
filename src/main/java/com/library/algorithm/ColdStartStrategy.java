package com.library.algorithm;

import com.library.entity.Book;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 冷启动推荐策略
 * 用于为新用户或没有足够历史数据的用户提供推荐
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ColdStartStrategy {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    /**
     * 为新用户生成推荐（返回图书ID列表）
     *
     * @param limit 推荐数量
     * @return 推荐的图书ID列表
     */
    public List<Long> recommendForNewUser(int limit) {
        log.info("为新用户生成热门推荐，数量: {}", limit);
        return fetchHotBooks(limit).stream()
                .map(Book::getId)
                .collect(Collectors.toList());
    }

    /**
     * 根据用户兴趣标签生成推荐（返回图书ID列表）
     *
     * @param user  用户对象
     * @param limit 推荐数量
     * @return 推荐的图书ID列表
     */
    public List<Long> recommendByInterests(User user, int limit) {
        log.info("根据用户兴趣标签生成推荐: userId={}, 数量: {}", user.getId(), limit);

        String interestTags = user.getInterestTags();
        if (interestTags == null || interestTags.trim().isEmpty()) {
            return recommendForNewUser(limit);
        }

        // 解析兴趣标签并搜索相关图书
        List<String> tags = parseInterestTags(interestTags);
        Set<Long> bookIds = new LinkedHashSet<>();

        for (String tag : tags) {
            if (bookIds.size() >= limit) break;
            List<Book> tagBooks = bookRepository
                    .searchBooks(tag, PageRequest.of(0, limit))
                    .getContent();
            tagBooks.stream().map(Book::getId).forEach(bookIds::add);
        }

        // 数量不足时用热门图书补充
        if (bookIds.size() < limit) {
            fetchHotBooks(limit).stream()
                    .map(Book::getId)
                    .filter(id -> !bookIds.contains(id))
                    .forEach(bookIds::add);
        }

        return bookIds.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 混合推荐策略：热门 + 最新 + 高分（返回图书ID列表）
     *
     * @param topN 推荐数量
     * @return 推荐的图书ID列表
     */
    public List<Long> hybridRecommendation(int topN) {
        log.info("使用混合推荐策略，数量: {}", topN);

        int perType = Math.max(1, topN / 3);
        Set<Long> recommendations = new LinkedHashSet<>();

        // 1. 热门图书
        fetchHotBooks(perType).stream()
                .map(Book::getId)
                .forEach(recommendations::add);

        // 2. 最新图书
        fetchLatestBooks(perType).stream()
                .map(Book::getId)
                .forEach(recommendations::add);

        // 3. 高评分图书
        fetchTopRatedBooks(perType).stream()
                .map(Book::getId)
                .forEach(recommendations::add);

        // 数量不足时补充热门图书
        if (recommendations.size() < topN) {
            fetchHotBooks(topN).stream()
                    .map(Book::getId)
                    .filter(id -> !recommendations.contains(id))
                    .forEach(recommendations::add);
        }

        return recommendations.stream().limit(topN).collect(Collectors.toList());
    }

    /**
     * 根据分类生成推荐（返回图书ID列表）
     *
     * @param categoryId 分类ID
     * @param limit      推荐数量
     * @return 推荐的图书ID列表
     */
    public List<Long> recommendByCategory(Long categoryId, int limit) {
        log.info("根据分类生成推荐，分类ID: {}, 数量: {}", categoryId, limit);
        try {
            // ✅ 用 new ArrayList<>() 包装，避免 UnmodifiableList 无法 sort
            List<Book> books = new ArrayList<>(bookRepository
                    .findByCategoryId(categoryId, PageRequest.of(0, limit))
                    .getContent());

            // 若当前分类无图书，尝试查询子分类
            if (books.isEmpty()) {
                log.info("分类 {} 下无直接图书，尝试查询子分类", categoryId);
                List<Long> childIds = categoryRepository.findAll().stream()
                        .filter(c -> categoryId.equals(c.getParentId()))
                        .map(c -> c.getId())
                        .collect(Collectors.toList());

                List<Book> childBooks = new ArrayList<>();
                for (Long childId : childIds) {
                    // ✅ 同样需要包装
                    List<Book> cb = new ArrayList<>(bookRepository
                            .findByCategoryId(childId, PageRequest.of(0, limit))
                            .getContent());
                    childBooks.addAll(cb);
                    if (childBooks.size() >= limit) break;
                }
                books = childBooks;
            }

            if (books.isEmpty()) {
                log.warn("分类 {} 及其子分类下均无图书，返回热门推荐", categoryId);
                return fetchHotBooks(limit).stream().map(Book::getId).collect(Collectors.toList());
            }

            // null 安全排序
            books.sort(Comparator.comparing(
                    book -> book.getBorrowCount() != null ? book.getBorrowCount() : 0,
                    Comparator.reverseOrder()
            ));

            return books.stream()
                    .distinct()
                    .limit(limit)
                    .map(Book::getId)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("根据分类推荐失败，categoryId={}", categoryId, e);
            return new ArrayList<>();
        }
    }


    // ==================== 私有辅助方法 ====================

    private List<Book> fetchHotBooks(int limit) {
        try {
            List<Book> books = bookRepository.findTop10ByStatusOrderByBorrowCountDesc(1);
            return books.size() > limit ? books.subList(0, limit) : books;
        } catch (Exception e) {
            log.error("获取热门图书失败", e);
            return new ArrayList<>();
        }
    }

    private List<Book> fetchLatestBooks(int limit) {
        try {
            List<Book> books = bookRepository.findTop10ByStatusOrderByCreatedAtDesc(1);
            return books.size() > limit ? books.subList(0, limit) : books;
        } catch (Exception e) {
            log.error("获取最新图书失败", e);
            return new ArrayList<>();
        }
    }

    private List<Book> fetchTopRatedBooks(int limit) {
        try {
            return bookRepository.findTopRatedBooks(1, PageRequest.of(0, limit));
        } catch (Exception e) {
            log.error("获取高评分图书失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 解析兴趣标签字符串，例如 ["Java","算法"] -> ["Java", "算法"]
     */
    private List<String> parseInterestTags(String interestTags) {
        try {
            String cleaned = interestTags.replaceAll("[\\[\\]\"]", "");
            return Arrays.stream(cleaned.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("解析兴趣标签失败: {}", interestTags, e);
            return new ArrayList<>();
        }
    }
}
