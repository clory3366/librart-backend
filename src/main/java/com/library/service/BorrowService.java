package com.library.service;

import com.library.entity.BorrowRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 借阅服务接口
 */
public interface BorrowService {

    /**
     * 借阅图书
     */
    BorrowRecord borrowBook(Long userId, Long bookId, Integer borrowDays);

    /**
     * 归还图书
     */
    BorrowRecord returnBook(Long recordId);

    /**
     * 续借图书
     */
    BorrowRecord renewBook(Long recordId);

    /**
     * 获取用户的借阅记录
     */
    Page<BorrowRecord> getUserBorrowRecords(Long userId, Pageable pageable);

    /**
     * 获取图书的借阅记录
     */
    Page<BorrowRecord> getBookBorrowRecords(Long bookId, Pageable pageable);

    /**
     * 获取逾期记录
     */
    Page<BorrowRecord> getOverdueRecords(Pageable pageable);

    /**
     * 检查用户是否可以借书（未还书数量限制）
     */
    boolean canBorrow(Long userId);
}
