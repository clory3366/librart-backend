package com.library.controller;

import com.library.entity.Favorite;
import com.library.entity.User;
import com.library.repository.UserRepository;
import com.library.service.FavoriteService;
import com.library.utils.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏管理控制器
 */
@Tag(name = "收藏管理", description = "图书收藏功能")
@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserRepository userRepository;

    @Operation(summary = "添加收藏", description = "收藏图书")
    @PostMapping("/{bookId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Favorite> addFavorite(
            @PathVariable Long bookId,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Favorite favorite = favoriteService.addFavorite(user.getId(), bookId);
        return ResponseResult.success("收藏成功", favorite);
    }

    @Operation(summary = "取消收藏", description = "取消收藏图书")
    @DeleteMapping("/{bookId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Void> removeFavorite(
            @PathVariable Long bookId,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        favoriteService.removeFavorite(user.getId(), bookId);
        return ResponseResult.success("取消收藏成功");
    }

    @Operation(summary = "我的收藏", description = "获取当前用户的收藏列表")
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Page<Favorite>> getMyFavorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Page<Favorite> favorites = favoriteService.getUserFavorites(
                user.getId(),
                PageRequest.of(page, size)
        );

        return ResponseResult.success(favorites);
    }

    @Operation(summary = "检查收藏状态", description = "检查是否已收藏某图书")
    @GetMapping("/check/{bookId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Boolean> checkFavorite(
            @PathVariable Long bookId,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        boolean isFavorite = favoriteService.isFavorite(user.getId(), bookId);
        return ResponseResult.success(isFavorite);
    }
}
