package com.library.controller;

import com.library.dto.response.RecommendationResponse;
import com.library.entity.User;
import com.library.repository.UserRepository;
import com.library.service.RecommendationService;
import com.library.utils.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 推荐管理控制器
 */
@Tag(name = "推荐管理", description = "智能图书推荐")
@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final UserRepository userRepository;

    @Operation(summary = "个性化推荐", description = "为当前用户生成个性化图书推荐")
    @GetMapping("/personal")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<List<RecommendationResponse>> getPersonalRecommendations(
            @RequestParam(defaultValue = "10") int topN,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        List<RecommendationResponse> recommendations =
                recommendationService.recommendForUser(user.getId(), topN);

        return ResponseResult.success("推荐成功", recommendations);
    }

    @Operation(summary = "热门推荐", description = "获取热门图书推荐（无需登录）")
    @GetMapping("/hot")
    public ResponseResult<List<RecommendationResponse>> getHotRecommendations(
            @RequestParam(defaultValue = "10") int topN) {

        List<RecommendationResponse> recommendations =
                recommendationService.getHotRecommendations(topN);

        return ResponseResult.success(recommendations);
    }

    @Operation(summary = "分类推荐", description = "基于分类的图书推荐")
    @GetMapping("/category/{categoryId}")
    public ResponseResult<List<RecommendationResponse>> getCategoryRecommendations(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "10") int topN) {

        List<RecommendationResponse> recommendations =
                recommendationService.recommendByCategory(categoryId, topN);

        return ResponseResult.success(recommendations);
    }

    @Operation(summary = "刷新推荐", description = "手动刷新用户推荐列表")
    @PostMapping("/refresh")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Void> refreshRecommendations(Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        recommendationService.refreshUserRecommendations(user.getId());

        return ResponseResult.success("推荐刷新已提交，请稍后查看");
    }

    @Operation(summary = "为指定用户推荐", description = "管理员功能：为指定用户生成推荐")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<List<RecommendationResponse>> getUserRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int topN) {

        List<RecommendationResponse> recommendations =
                recommendationService.recommendForUser(userId, topN);

        return ResponseResult.success(recommendations);
    }
}
