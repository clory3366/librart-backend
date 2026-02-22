package com.library.repository;

import com.library.entity.BorrowRecord;
import com.library.entity.BorrowRecord.BorrowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    // 查询用户的借阅记录
    Page<BorrowRecord> findByUserId(Long userId, Pageable pageable);

    // 查询图书的借阅记录
    Page<BorrowRecord> findByBookId(Long bookId, Pageable pageable);

    // 查询用户特定状态的借阅记录
    List<BorrowRecord> findByUserIdAndStatus(Long userId, BorrowStatus status);

    // 查询所有特定状态的记录
    Page<BorrowRecord> findByStatus(BorrowStatus status, Pageable pageable);
}
