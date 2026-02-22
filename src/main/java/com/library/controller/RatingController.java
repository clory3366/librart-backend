package com.library.controller;

import com.library.dto.request.RatingRequest;
import com.library.entity.Rating;
import com.library.entity.User;
import com.library.repository.UserRepository;
import com.library.service.RatingService;
import com.library.utils.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 评分管理控制器
 */
@Tag(name = "评分管理", description = "图书评分和评论")
@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;
    private final UserRepository userRepository;

    @Operation(summary = "评价图书", description = "用户对图书进行评分和评论")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Rating> rateBook(
            @Valid @RequestBody RatingRequest request,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Rating rating = ratingService.rateBook(
                user.getId(),
                request.getBookId(),
                request.getScore(),
                request.getComment()
        );

        return ResponseResult.success("评价成功", rating);
    }

    @Operation(summary = "修改评价", description = "修改已有的评分和评论")
    @PutMapping("/{ratingId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Rating> updateRating(
            @PathVariable Long ratingId,
            @Valid @RequestBody RatingRequest request) {

        Rating rating = ratingService.updateRating(
                ratingId,
                request.getScore(),
                request.getComment()
        );

        return ResponseResult.success("修改成功", rating);
    }

    @Operation(summary = "删除评价", description = "删除自己的评价")
    @DeleteMapping("/{ratingId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Void> deleteRating(@PathVariable Long ratingId) {
        ratingService.deleteRating(ratingId);
        return ResponseResult.success("删除成功");
    }

    @Operation(summary = "图书评价列表", description = "获取图书的所有评价")
    @GetMapping("/book/{bookId}")
    public ResponseResult<Page<Rating>> getBookRatings(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Rating> ratings = ratingService.getBookRatings(
                bookId,
                PageRequest.of(page, size)
        );

        return ResponseResult.success(ratings);
    }

    @Operation(summary = "我的评价列表", description = "获取当前用户的所有评价")
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Page<Rating>> getMyRatings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Page<Rating> ratings = ratingService.getUserRatings(
                user.getId(),
                PageRequest.of(page, size)
        );

        return ResponseResult.success(ratings);
    }
}
