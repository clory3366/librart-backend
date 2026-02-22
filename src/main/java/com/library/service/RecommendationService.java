package com.library.service;

import com.library.dto.response.RecommendationResponse;

import java.util.List;

/**
 * 推荐服务接口
 */
public interface RecommendationService {

    /**
     * 为用户生成个性化推荐
     * @param userId 用户ID
     * @param topN 推荐数量
     * @return 推荐结果列表
     */
    List<RecommendationResponse> recommendForUser(Long userId, int topN);

    /**
     * 获取热门图书推荐
     * @param topN 推荐数量
     * @return 推荐结果列表
     */
    List<RecommendationResponse> getHotRecommendations(int topN);

    /**
     * 基于分类推荐
     * @param categoryId 分类ID
     * @param topN 推荐数量
     * @return 推荐结果列表
     */
    List<RecommendationResponse> recommendByCategory(Long categoryId, int topN);

    /**
     * 为用户刷新推荐
     * @param userId 用户ID
     */
    void refreshUserRecommendations(Long userId);
}
