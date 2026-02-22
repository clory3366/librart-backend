package com.library.controller;

import com.library.dto.request.BorrowRequest;
import com.library.dto.response.BorrowResponse;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.UserRepository;
import com.library.service.BorrowService;
import com.library.utils.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 借阅管理控制器
 */
@Tag(name = "借阅管理", description = "图书借阅、归还、续借")
@RestController
@RequestMapping("/borrows")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Operation(summary = "借阅图书", description = "用户借阅图书")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<BorrowResponse> borrowBook(
            @Valid @RequestBody BorrowRequest request,
            Authentication authentication) {

        // 从认证信息获取用户ID
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        BorrowRecord record = borrowService.borrowBook(
                user.getId(),
                request.getBookId(),
                request.getBorrowDays()
        );

        BorrowResponse response = convertToResponse(record);
        return ResponseResult.success("借阅成功", response);
    }

    @Operation(summary = "归还图书", description = "用户归还已借图书")
    @PutMapping("/{recordId}/return")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<BorrowResponse> returnBook(@PathVariable Long recordId) {
        BorrowRecord record = borrowService.returnBook(recordId);
        BorrowResponse response = convertToResponse(record);
        return ResponseResult.success("归还成功", response);
    }

    @Operation(summary = "续借图书", description = "用户续借图书")
    @PutMapping("/{recordId}/renew")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<BorrowResponse> renewBook(@PathVariable Long recordId) {
        BorrowRecord record = borrowService.renewBook(recordId);
        BorrowResponse response = convertToResponse(record);
        return ResponseResult.success("续借成功", response);
    }

    @Operation(summary = "我的借阅记录", description = "获取当前用户的借阅记录")
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseResult<Page<BorrowResponse>> getMyBorrowRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Page<BorrowRecord> records = borrowService.getUserBorrowRecords(
                user.getId(),
                PageRequest.of(page, size)
        );

        Page<BorrowResponse> response = records.map(this::convertToResponse);
        return ResponseResult.success(response);
    }

    @Operation(summary = "图书借阅记录", description = "获取指定图书的借阅记录")
    @GetMapping("/book/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Page<BorrowResponse>> getBookBorrowRecords(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<BorrowRecord> records = borrowService.getBookBorrowRecords(
                bookId,
                PageRequest.of(page, size)
        );

        Page<BorrowResponse> response = records.map(this::convertToResponse);
        return ResponseResult.success(response);
    }

    @Operation(summary = "用户借阅记录", description = "获取指定用户的借阅记录")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Page<BorrowResponse>> getUserBorrowRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<BorrowRecord> records = borrowService.getUserBorrowRecords(
                userId,
                PageRequest.of(page, size)
        );

        Page<BorrowResponse> response = records.map(this::convertToResponse);
        return ResponseResult.success(response);
    }

    @Operation(summary = "逾期记录", description = "获取所有逾期未还的借阅记录")
    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Page<BorrowResponse>> getOverdueRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<BorrowRecord> records = borrowService.getOverdueRecords(
                PageRequest.of(page, size)
        );

        Page<BorrowResponse> response = records.map(this::convertToResponse);
        return ResponseResult.success(response);
    }

    // 辅助方法：转换为响应DTO
    private BorrowResponse convertToResponse(BorrowRecord record) {
        BorrowResponse response = new BorrowResponse();
        BeanUtils.copyProperties(record, response);

        // 填充图书信息
        bookRepository.findById(record.getBookId()).ifPresent(book -> {
            response.setBookTitle(book.getTitle());
            response.setBookCover(book.getCoverUrl());
        });

        // 填充用户信息
        userRepository.findById(record.getUserId()).ifPresent(user -> {
            response.setUsername(user.getUsername());
        });

        return response;
    }
}
