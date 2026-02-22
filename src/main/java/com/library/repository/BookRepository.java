package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 图书数据访问接口
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * 根据ISBN查找图书
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * 根据分类ID分页查询图书
     */
    Page<Book> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * 根据状态分页查询图书
     */
    Page<Book> findByStatus(Integer status, Pageable pageable);

    /**
     * 搜索图书（标题或作者包含关键字）
     */
    @Query("SELECT b FROM Book b WHERE b.title LIKE %:keyword% OR b.author LIKE %:keyword%")
    Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 获取热门图书（按借阅次数降序）
     * 注意：这里返回List而不是直接限制数量
     */
    List<Book> findTop10ByStatusOrderByBorrowCountDesc(Integer status);

    /**
     * 获取最新图书（按创建时间降序）
     */
    List<Book> findTop10ByStatusOrderByCreatedAtDesc(Integer status);

    /**
     * 获取高评分图书
     */
    @Query("SELECT b FROM Book b WHERE b.status = :status AND b.ratingCount > 0 ORDER BY b.ratingAvg DESC")
    List<Book> findTopRatedBooks(@Param("status") Integer status, Pageable pageable);

    /**
     * 根据标题模糊查询
     */
    Page<Book> findByTitleContaining(String title, Pageable pageable);

    /**
     * 根据作者模糊查询
     */
    Page<Book> findByAuthorContaining(String author, Pageable pageable);

    /**
     * 检查ISBN是否存在
     */
    boolean existsByIsbn(String isbn);
}
