package com.library.service;

import com.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 图书服务接口
 */
public interface BookService {

    /**
     * 创建图书
     */
    Book createBook(Book book);

    /**
     * 根据ID获取图书
     */
    Book getBookById(Long id);

    /**
     * 更新图书信息
     */
    Book updateBook(Long id, Book book);

    /**
     * 删除图书
     */
    void deleteBook(Long id);

    /**
     * 分页查询所有图书
     */
    Page<Book> getAllBooks(Pageable pageable);

    /**
     * 搜索图书（按标题或作者）
     */
    Page<Book> searchBooks(String keyword, Pageable pageable);

    /**
     * 根据分类ID查询图书
     */
    Page<Book> getBooksByCategory(Long categoryId, Pageable pageable);

    /**
     * 获取热门图书
     */
    List<Book> getHotBooks(int limit);

    /**
     * 获取最新图书
     */
    List<Book> getLatestBooks(int limit);

    /**
     * 增加图书库存
     */
    void increaseStock(Long bookId, int quantity);

    /**
     * 减少图书库存
     */
    void decreaseStock(Long bookId, int quantity);
}
