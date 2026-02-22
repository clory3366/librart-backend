package com.library.service.impl;

import com.library.entity.Book;
import com.library.repository.BookRepository;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 图书服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    /**
     * 新增图书。
     * 创建后同时清除热门图书列表缓存（新书可能影响排行）。
     */
    @Override
    @CacheEvict(value = "hotBooks", allEntries = true)
    public Book createBook(Book book) {
        // 检查ISBN是否已存在
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new RuntimeException("ISBN已存在");
        }

        // 初始化库存
        if (book.getTotalQuantity() == null) {
            book.setTotalQuantity(0);
        }
        if (book.getAvailableQuantity() == null) {
            book.setAvailableQuantity(book.getTotalQuantity());
        }

        // 初始化统计数据
        if (book.getBorrowCount() == null) {
            book.setBorrowCount(0);
        }
        if (book.getRatingCount() == null) {
            book.setRatingCount(0);
        }

        log.info("新增图书：isbn={}", book.getIsbn());
        return bookRepository.save(book);
    }

    /**
     * 根据ID查询图书详情。
     * 缓存key为图书ID，缓存时间由 RedisConfig 中 bookDetail 分区决定（10分钟）。
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "bookDetail", key = "#id")
    public Book getBookById(Long id) {
        log.info("查询图书详情（未命中缓存）：id={}", id);
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图书不存在"));
    }

    /**
     * 更新图书信息。
     * 清除该图书的详情缓存，防止返回旧数据。
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "bookDetail", key = "#id"),
            @CacheEvict(value = "hotBooks", allEntries = true)
    })
    public Book updateBook(Long id, Book book) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图书不存在"));

        // 仅更新非空字段（避免覆盖为null）
        if (book.getTitle() != null) {
            existingBook.setTitle(book.getTitle());
        }
        if (book.getAuthor() != null) {
            existingBook.setAuthor(book.getAuthor());
        }
        if (book.getPublisher() != null) {
            existingBook.setPublisher(book.getPublisher());
        }
        if (book.getPublishDate() != null) {
            existingBook.setPublishDate(book.getPublishDate());
        }
        if (book.getDescription() != null) {
            existingBook.setDescription(book.getDescription());
        }
        if (book.getCoverUrl() != null) {
            existingBook.setCoverUrl(book.getCoverUrl());
        }
        if (book.getCategory() != null) {
            existingBook.setCategory(book.getCategory());
        }
        if (book.getPrice() != null) {
            existingBook.setPrice(book.getPrice());
        }

        log.info("更新图书信息：id={}", id);
        return bookRepository.save(existingBook);
    }

    /**
     * 删除图书。
     * 清除该图书详情缓存及热门列表缓存。
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "bookDetail", key = "#id"),
            @CacheEvict(value = "hotBooks", allEntries = true)
    })
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图书不存在"));

        // 检查是否有未归还的借阅记录
        if (book.getAvailableQuantity() < book.getTotalQuantity()) {
            throw new RuntimeException("该图书还有借阅记录，无法删除");
        }

        log.info("删除图书：id={}", id);
        bookRepository.delete(book);
    }

    /**
     * 分页查询所有上架图书（不缓存，数据变动频繁且分页参数多变）。
     */
    @Override
    @Transactional(readOnly = true)
    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findByStatus(1, pageable);
    }

    /**
     * 关键字搜索图书（不缓存，搜索词组合过多）。
     */
    @Override
    @Transactional(readOnly = true)
    public Page<Book> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.searchBooks(keyword, pageable);
    }

    /**
     * 按分类分页查询（不缓存，分页参数多变）。
     */
    @Override
    @Transactional(readOnly = true)
    public Page<Book> getBooksByCategory(Long categoryId, Pageable pageable) {
        return bookRepository.findByCategoryId(categoryId, pageable);
    }

    /**
     * 获取热门图书列表。
     * 缓存key：hot:{limit}，例如 "hot:10"
     * 缓存时间由 RedisConfig 中 hotBooks 分区决定（1小时）
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "hotBooks", key = "'hot:' + #limit")
    public List<Book> getHotBooks(int limit) {
        log.info("查询热门图书（未命中缓存）：limit={}", limit);
        return bookRepository.findTop10ByStatusOrderByBorrowCountDesc(1)
                .stream()
                .limit(limit)
                .toList();
    }

    /**
     * 获取最新图书列表。
     * 缓存key：latest:{limit}，例如 "latest:10"
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "hotBooks", key = "'latest:' + #limit")
    public List<Book> getLatestBooks(int limit) {
        log.info("查询最新图书（未命中缓存）：limit={}", limit);
        return bookRepository.findTop10ByStatusOrderByCreatedAtDesc(1)
                .stream()
                .limit(limit)
                .toList();
    }

    /**
     * 增加库存。
     * 清除该图书详情缓存（库存数量变化需实时反映）。
     */
    @Override
    @CacheEvict(value = "bookDetail", key = "#bookId")
    public void increaseStock(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("图书不存在"));
        book.setTotalQuantity(book.getTotalQuantity() + quantity);
        book.setAvailableQuantity(book.getAvailableQuantity() + quantity);
        log.info("增加库存：bookId={}, quantity={}", bookId, quantity);
        bookRepository.save(book);
    }

    /**
     * 减少可借数量（借出时调用）。
     * 清除该图书详情缓存（库存数量变化需实时反映）。
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "bookDetail", key = "#bookId"),
            @CacheEvict(value = "hotBooks", allEntries = true)  // 借阅量变化影响热门排行
    })
    public void decreaseStock(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("图书不存在"));

        if (book.getAvailableQuantity() < quantity) {
            throw new RuntimeException("可借数量不足");
        }

        book.setAvailableQuantity(book.getAvailableQuantity() - quantity);
        log.info("减少库存：bookId={}, quantity={}", bookId, quantity);
        bookRepository.save(book);
    }
}
