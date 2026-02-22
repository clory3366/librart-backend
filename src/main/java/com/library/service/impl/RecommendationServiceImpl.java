package com.library.service.impl;

import com.library.algorithm.CollaborativeFiltering;
import com.library.algorithm.ColdStartStrategy;
import com.library.dto.response.RecommendationResponse;
import com.library.entity.Book;
import com.library.entity.Recommendation;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.RatingRepository;
import com.library.repository.RecommendationRepository;
import com.library.repository.UserRepository;
import com.library.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RecommendationServiceImpl implements RecommendationService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final RatingRepository ratingRepository;
    private final RecommendationRepository recommendationRepository;
    private final CollaborativeFiltering collaborativeFiltering;
    private final ColdStartStrategy coldStartStrategy;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "userRecommendations", key = "#userId + #topN")
    public List<RecommendationResponse> recommendForUser(Long userId, int topN) {
        log.info("为用户生成推荐（未命中缓存）：userId={}, topN={}", userId, topN);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        long ratingCount = ratingRepository.findByUserId(userId).size();
        log.info("用户评分记录数：{}", ratingCount);

        final List<Long> recommendedBookIds;

        if (ratingCount == 0) {
            log.info("完全新用户，使用混合冷启动推荐");
            recommendedBookIds = new ArrayList<>(coldStartStrategy.hybridRecommendation(topN));

        } else if (ratingCount < 5) {
            log.info("使用冷启动策略：用户评分数={}", ratingCount);
            recommendedBookIds = new ArrayList<>(coldStartStrategy.recommendByInterests(user, topN));

        } else {
            log.info("使用协同过滤算法");
            List<Long> cfBookIds;
            try {
                Map<Long, Double> cfResult = collaborativeFiltering.recommendForUser(userId, topN);
                cfBookIds = new ArrayList<>(cfResult.keySet());

                if (cfBookIds.size() < topN) {
                    log.warn("协同过滤推荐不足（{}条），补充冷启动推荐", cfBookIds.size());
                    List<Long> coldStartRecs = coldStartStrategy.hybridRecommendation(
                            topN - cfBookIds.size());
                    final List<Long> existingIds = new ArrayList<>(cfBookIds);
                    coldStartRecs.stream()
                            .filter(id -> !existingIds.contains(id))
                            .forEach(cfBookIds::add);
                }
            } catch (Exception e) {
                log.error("协同过滤失败，回退使用冷启动策略", e);
                cfBookIds = new ArrayList<>(coldStartStrategy.hybridRecommendation(topN));
            }
            recommendedBookIds = cfBookIds;
        }

        return convertToRecommendationResponses(recommendedBookIds);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "hotRecommendations", key = "#topN")
    public List<RecommendationResponse> getHotRecommendations(int topN) {
        log.info("获取热门推荐（未命中缓存）：topN={}", topN);
        List<Long> hotBookIds = coldStartStrategy.recommendForNewUser(topN);
        return convertToRecommendationResponses(hotBookIds);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "categoryRecommendations", key = "#categoryId + #topN")
    public List<RecommendationResponse> recommendByCategory(Long categoryId, int topN) {
        log.info("基于分类推荐（未命中缓存）：categoryId={}, topN={}", categoryId, topN);
        List<Long> categoryBookIds = coldStartStrategy.recommendByCategory(categoryId, topN);
        return convertToRecommendationResponses(categoryBookIds);
    }

    @Override
    @Async
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "userRecommendations", key = "#userId + 5"),
            @CacheEvict(value = "userRecommendations", key = "#userId + 10"),
            @CacheEvict(value = "userRecommendations", key = "#userId + 20")
    })
    public void refreshUserRecommendations(Long userId) {
        log.info("开始刷新用户推荐：userId={}", userId);

        try {
            userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            List<RecommendationResponse> recommendations =
                    generateRecommendationsDirectly(userId, 20);

            recommendationRepository.deleteByUserId(userId);

            List<Recommendation> newRecs = recommendations.stream()
                    .map(rec -> {
                        Recommendation recommendation = new Recommendation();
                        recommendation.setUserId(userId);
                        recommendation.setBookId(rec.getBookId());
                        recommendation.setScore(rec.getScore());
                        recommendation.setAlgorithm(rec.getAlgorithm());
                        return recommendation;
                    })
                    .collect(Collectors.toList());

            recommendationRepository.saveAll(newRecs);
            log.info("用户推荐刷新完成：userId={}, count={}", userId, newRecs.size());

        } catch (Exception e) {
            log.error("刷新用户推荐失败：userId={}", userId, e);
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 直接生成推荐，不经过缓存代理。
     * 供 refreshUserRecommendations 内部调用，
     * 避免 self-invocation 导致 @Cacheable 注解失效。
     */
    private List<RecommendationResponse> generateRecommendationsDirectly(Long userId, int topN) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        long ratingCount = ratingRepository.findByUserId(userId).size();
        final List<Long> bookIds;

        if (ratingCount == 0) {
            bookIds = new ArrayList<>(coldStartStrategy.hybridRecommendation(topN));

        } else if (ratingCount < 5) {
            bookIds = new ArrayList<>(coldStartStrategy.recommendByInterests(user, topN));

        } else {
            List<Long> cfBookIds;
            try {
                Map<Long, Double> cfResult = collaborativeFiltering.recommendForUser(userId, topN);
                cfBookIds = new ArrayList<>(cfResult.keySet());

                if (cfBookIds.size() < topN) {
                    List<Long> supplement = coldStartStrategy.hybridRecommendation(
                            topN - cfBookIds.size());
                    final List<Long> existing = new ArrayList<>(cfBookIds);
                    supplement.stream()
                            .filter(id -> !existing.contains(id))
                            .forEach(cfBookIds::add);
                }
            } catch (Exception e) {
                log.error("协同过滤失败（刷新场景），回退冷启动", e);
                cfBookIds = new ArrayList<>(coldStartStrategy.hybridRecommendation(topN));
            }
            bookIds = cfBookIds;
        }

        return convertToRecommendationResponses(bookIds);
    }

    /**
     * 将图书ID列表批量转换为推荐响应对象。
     * 使用 findAllById 一次性批量查询，避免 N+1 问题。
     */
    private List<RecommendationResponse> convertToRecommendationResponses(List<Long> bookIds) {
        if (bookIds == null || bookIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Book> books = bookRepository.findAllById(bookIds);
        Map<Long, Book> bookMap = books.stream()
                .collect(Collectors.toMap(Book::getId, b -> b));

        List<RecommendationResponse> responses = new ArrayList<>();
        for (Long bookId : bookIds) {
            Book book = bookMap.get(bookId);
            if (book != null) {
                RecommendationResponse response = new RecommendationResponse();
                response.setBookId(book.getId());
                response.setTitle(book.getTitle());
                response.setAuthor(book.getAuthor());
                response.setCoverUrl(book.getCoverUrl());
                response.setRatingAvg(book.getRatingAvg());
                response.setBorrowCount(book.getBorrowCount());
                response.setScore(BigDecimal.ZERO);
                response.setAlgorithm("hybrid");
                responses.add(response);
            }
        }

        return responses;
    }
}
