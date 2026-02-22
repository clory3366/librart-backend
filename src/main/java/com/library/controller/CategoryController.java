package com.library.controller;

import com.library.entity.Category;
import com.library.service.CategoryService;
import com.library.utils.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理控制器
 */
@Tag(name = "分类管理", description = "图书分类管理")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "创建分类", description = "管理员创建新分类")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Category> createCategory(@Valid @RequestBody Category category) {
        Category created = categoryService.createCategory(category);
        return ResponseResult.success("创建成功", created);
    }

    @Operation(summary = "更新分类", description = "管理员更新分类信息")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Category> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody Category category) {

        Category updated = categoryService.updateCategory(id, category);
        return ResponseResult.success("更新成功", updated);
    }

    @Operation(summary = "删除分类", description = "管理员删除分类")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseResult.success("删除成功");
    }

    @Operation(summary = "获取分类详情", description = "根据ID获取分类详细信息")
    @GetMapping("/{id}")
    public ResponseResult<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        return ResponseResult.success(category);
    }

    @Operation(summary = "获取所有分类", description = "获取所有分类列表")
    @GetMapping
    public ResponseResult<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseResult.success(categories);
    }
}
