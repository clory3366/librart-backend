package com.library.algorithm;

import com.library.entity.Book;
import com.library.entity.Rating;
import com.library.repository.BookRepository;
import com.library.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 基于物品的协同过滤推荐算法
 * Item-Based Collaborative Filtering
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CollaborativeFiltering {

    private final RatingRepository ratingRepository;
    private final BookRepository bookRepository;

    @Value("${recommendation.item-based-cf.neighbor-size:20}")
    private int neighborSize;

    @Value("${recommendation.item-based-cf.min-similarity:0.3}")
    private double minSimilarity;

    /**
     * 为用户生成推荐列表
     * @param userId 用户ID
     * @param topN 推荐数量
     * @return 推荐的图书ID及分数
     */
    public Map<Long, Double> recommendForUser(Long userId, int topN) {
        log.info("为用户 {} 生成推荐", userId);

        // 1. 获取用户的评分记录
        List<Rating> userRatings = ratingRepository.findByUserId(userId);
        if (userRatings.isEmpty()) {
            log.warn("用户 {} 没有评分记录，使用冷启动策略", userId);
            return Collections.emptyMap();
        }

        // 2. 获取用户已评分的图书ID
        Set<Long> ratedBookIds = userRatings.stream()
                .map(Rating::getBookId)
                .collect(Collectors.toSet());

        // 3. 构建用户-图书评分矩阵
        Map<Long, Map<Long, Integer>> userBookRatings = buildRatingMatrix();

        // 4. 计算图书相似度矩阵
        Map<Long, Map<Long, Double>> bookSimilarities = calculateBookSimilarities(userBookRatings);

        // 5. 为用户生成推荐
        Map<Long, Double> recommendations = new HashMap<>();

        for (Rating rating : userRatings) {
            Long bookId = rating.getBookId();
            int userScore = rating.getScore();

            // 获取与该图书相似的其他图书
            Map<Long, Double> similarBooks = bookSimilarities.getOrDefault(bookId, Collections.emptyMap());

            for (Map.Entry<Long, Double> entry : similarBooks.entrySet()) {
                Long similarBookId = entry.getKey();
                Double similarity = entry.getValue();

                // 跳过用户已评分的图书
                if (ratedBookIds.contains(similarBookId)) {
                    continue;
                }

                // 跳过相似度过低的图书
                if (similarity < minSimilarity) {
                    continue;
                }

                // 计算预测分数：用户评分 * 相似度
                double predictedScore = userScore * similarity;

                // 累加预测分数
                recommendations.merge(similarBookId, predictedScore, Double::sum);
            }
        }

        // 6. 按预测分数排序，返回Top-N
        return recommendations.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    /**
     * 构建用户-图书评分矩阵
     * @return Map<userId, Map<bookId, score>>
     */
    private Map<Long, Map<Long, Integer>> buildRatingMatrix() {
        List<Rating> allRatings = ratingRepository.findAll();

        Map<Long, Map<Long, Integer>> matrix = new HashMap<>();

        for (Rating rating : allRatings) {
            Long userId = rating.getUserId();
            Long bookId = rating.getBookId();
            Integer score = rating.getScore();

            matrix.computeIfAbsent(userId, k -> new HashMap<>())
                    .put(bookId, score);
        }

        log.info("评分矩阵构建完成：用户数={}, 评分总数={}",
                matrix.size(), allRatings.size());

        return matrix;
    }

    /**
     * 计算图书间的相似度
     * @param userBookRatings 用户-图书评分矩阵
     * @return Map<bookId, Map<similarBookId, similarity>>
     */
    private Map<Long, Map<Long, Double>> calculateBookSimilarities(
            Map<Long, Map<Long, Integer>> userBookRatings) {

        log.info("开始计算图书相似度...");

        // 获取所有图书ID
        Set<Long> allBookIds = userBookRatings.values().stream()
                .flatMap(m -> m.keySet().stream())
                .collect(Collectors.toSet());

        Map<Long, Map<Long, Double>> similarities = new HashMap<>();

        // 计算每对图书之间的相似度
        List<Long> bookIdList = new ArrayList<>(allBookIds);
        for (int i = 0; i < bookIdList.size(); i++) {
            Long bookId1 = bookIdList.get(i);
            Map<Long, Double> bookSimilarities = new HashMap<>();

            for (int j = i + 1; j < bookIdList.size(); j++) {
                Long bookId2 = bookIdList.get(j);

                // 计算余弦相似度
                double similarity = calculateCosineSimilarity(
                        bookId1, bookId2, userBookRatings);

                if (similarity > minSimilarity) {
                    bookSimilarities.put(bookId2, similarity);

                    // 相似度矩阵是对称的
                    similarities.computeIfAbsent(bookId2, k -> new HashMap<>())
                            .put(bookId1, similarity);
                }
            }

            // 限制每本书的相似邻居数量
            Map<Long, Double> topNeighbors = bookSimilarities.entrySet().stream()
                    .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                    .limit(neighborSize)
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (e1, e2) -> e1,
                            LinkedHashMap::new
                    ));

            if (!topNeighbors.isEmpty()) {
                similarities.put(bookId1, topNeighbors);
            }
        }

        log.info("图书相似度计算完成：图书总数={}, 相似关系数={}",
                allBookIds.size(),
                similarities.values().stream().mapToInt(Map::size).sum());

        return similarities;
    }

    /**
     * 计算两本图书的余弦相似度
     * @param bookId1 图书1
     * @param bookId2 图书2
     * @param userBookRatings 用户评分矩阵
     * @return 余弦相似度 [0, 1]
     */
    private double calculateCosineSimilarity(
            Long bookId1, Long bookId2,
            Map<Long, Map<Long, Integer>> userBookRatings) {

        // 找到同时评价过这两本书的用户
        List<Long> commonUsers = new ArrayList<>();
        List<Integer> ratings1 = new ArrayList<>();
        List<Integer> ratings2 = new ArrayList<>();

        for (Map.Entry<Long, Map<Long, Integer>> entry : userBookRatings.entrySet()) {
            Map<Long, Integer> bookRatings = entry.getValue();

            if (bookRatings.containsKey(bookId1) && bookRatings.containsKey(bookId2)) {
                commonUsers.add(entry.getKey());
                ratings1.add(bookRatings.get(bookId1));
                ratings2.add(bookRatings.get(bookId2));
            }
        }

        // 如果没有共同用户，相似度为0
        if (commonUsers.isEmpty()) {
            return 0.0;
        }

        // 计算余弦相似度
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < commonUsers.size(); i++) {
            int r1 = ratings1.get(i);
            int r2 = ratings2.get(i);

            dotProduct += r1 * r2;
            norm1 += r1 * r1;
            norm2 += r2 * r2;
        }

        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
