package com.library.controller;

import com.library.dto.request.BookCreateRequest;
import com.library.dto.request.BookUpdateRequest;
import com.library.dto.response.BookResponse;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.entity.User;
import com.library.repository.CategoryRepository;
import com.library.repository.UserRepository;
import com.library.service.BookService;
import com.library.service.BrowseHistoryService;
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

import java.util.List;
import java.util.stream.Collectors;

/**
 * 图书管理控制器
 */
@Tag(name = "图书管理", description = "图书信息管理")
@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final CategoryRepository categoryRepository;
    private final BrowseHistoryService browseHistoryService;
    private final UserRepository userRepository;  // 新增：用于获取用户信息

    @Operation(summary = "创建图书", description = "管理员添加新图书")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<BookResponse> createBook(@Valid @RequestBody BookCreateRequest request) {
        // 构建Book对象
        Book book = new Book();
        BeanUtils.copyProperties(request, book);

        // 设置分类
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        book.setCategory(category);

        // 创建图书
        Book createdBook = bookService.createBook(book);

        // 构建响应
        BookResponse response = convertToResponse(createdBook);

        return ResponseResult.success("创建成功", response);
    }

    @Operation(summary = "根据ID获取图书", description = "查看图书详情")
    @GetMapping("/{id}")
    public ResponseResult<BookResponse> getBookById(
            @PathVariable Long id,
            Authentication authentication) {

        // 获取图书信息
        Book book = bookService.getBookById(id);

        // 记录浏览历史（仅登录用户）
        if (authentication != null && authentication.isAuthenticated()) {
            try {
                String username = authentication.getName();
                // 排除匿名用户
                if (!"anonymousUser".equals(username)) {
                    User user = userRepository.findByUsername(username)
                            .orElse(null);

                    if (user != null) {
                        // 异步记录浏览历史，避免影响主流程
                        browseHistoryService.recordBrowse(user.getId(), id);
                    }
                }
            } catch (Exception e) {
                // 浏览历史记录失败不影响主流程，只记录日志
                System.err.println("记录浏览历史失败: " + e.getMessage());
            }
        }

        BookResponse response = convertToResponse(book);
        return ResponseResult.success(response);
    }

    @Operation(summary = "更新图书", description = "管理员更新图书信息")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<BookResponse> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookUpdateRequest request) {

        // 构建更新对象
        Book updateBook = new Book();
        BeanUtils.copyProperties(request, updateBook);

        // 设置分类
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            updateBook.setCategory(category);
        }

        // 更新图书
        Book updatedBook = bookService.updateBook(id, updateBook);

        BookResponse response = convertToResponse(updatedBook);
        return ResponseResult.success("更新成功", response);
    }

    @Operation(summary = "删除图书", description = "管理员删除图书")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseResult.success("删除成功");
    }

    @Operation(summary = "分页查询图书", description = "获取所有图书列表")
    @GetMapping
    public ResponseResult<Page<BookResponse>> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Book> books = bookService.getAllBooks(PageRequest.of(page, size));
        Page<BookResponse> response = books.map(this::convertToResponse);

        return ResponseResult.success(response);
    }

    @Operation(summary = "搜索图书", description = "按标题或作者搜索图书")
    @GetMapping("/search")
    public ResponseResult<Page<BookResponse>> searchBooks(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Book> books = bookService.searchBooks(keyword, PageRequest.of(page, size));
        Page<BookResponse> response = books.map(this::convertToResponse);

        return ResponseResult.success(response);
    }

    @Operation(summary = "根据分类查询图书", description = "获取指定分类的图书")
    @GetMapping("/category/{categoryId}")
    public ResponseResult<Page<BookResponse>> getBooksByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Book> books = bookService.getBooksByCategory(categoryId, PageRequest.of(page, size));
        Page<BookResponse> response = books.map(this::convertToResponse);

        return ResponseResult.success(response);
    }

    @Operation(summary = "获取热门图书", description = "获取借阅次数最多的图书")
    @GetMapping("/hot")
    public ResponseResult<List<BookResponse>> getHotBooks(
            @RequestParam(defaultValue = "10") int limit) {

        List<Book> books = bookService.getHotBooks(limit);
        List<BookResponse> response = books.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseResult.success(response);
    }

    @Operation(summary = "获取最新图书", description = "获取最新上架的图书")
    @GetMapping("/latest")
    public ResponseResult<List<BookResponse>> getLatestBooks(
            @RequestParam(defaultValue = "10") int limit) {

        List<Book> books = bookService.getLatestBooks(limit);
        List<BookResponse> response = books.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseResult.success(response);
    }

    /**
     * 转换为响应DTO
     */
    private BookResponse convertToResponse(Book book) {
        BookResponse response = new BookResponse();
        BeanUtils.copyProperties(book, response);

        if (book.getCategory() != null) {
            response.setCategoryId(book.getCategory().getId());
            response.setCategoryName(book.getCategory().getName());
        }

        return response;
    }
}
