package com.library.service.impl;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.BorrowRecord.BorrowStatus;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.UserRepository;
import com.library.service.BorrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 借阅服务实现类
 */
@Service
@RequiredArgsConstructor
@Transactional
public class BorrowServiceImpl implements BorrowService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    private static final int MAX_BORROW_COUNT = 5;  // 最大借书数量
    private static final int MAX_RENEW_COUNT = 2;   // 最大续借次数

    @Override
    public BorrowRecord borrowBook(Long userId, Long bookId, Integer borrowDays) {
        // ===== 添加调试日志 =====
        System.out.println("🔍 借书参数检查:");
        System.out.println("   userId: " + userId);
        System.out.println("   bookId: " + bookId);
        System.out.println("   borrowDays: " + borrowDays);
        // =======================
        // 1. 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 2. 检查图书是否存在且可借
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("图书不存在"));

        if (!book.isAvailable()) {
            throw new RuntimeException("图书不可借：库存不足或已下架");
        }

        // 3. 检查用户借书数量限制
        if (!canBorrow(userId)) {
            throw new RuntimeException("借阅数量已达上限（" + MAX_BORROW_COUNT + "本）");
        }

        // 4. 创建借阅记录
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(borrowDays != null ? borrowDays : 30));
        record.setStatus(BorrowStatus.BORROWING);
        record.setRenewCount(0);

        // 5. 减少图书库存
        book.borrowOne();
        bookRepository.save(book);

        // 6. 保存借阅记录
        return borrowRecordRepository.save(record);
    }

    @Override
    public BorrowRecord returnBook(Long recordId) {
        // 1. 获取借阅记录
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("借阅记录不存在"));

        if (record.getStatus() != BorrowStatus.BORROWING) {
            throw new RuntimeException("该记录不是借阅中状态，无法归还");
        }

        // 2. 更新借阅记录
        record.setReturnDate(LocalDateTime.now());

        // 检查是否逾期
        if (LocalDateTime.now().isAfter(record.getDueDate())) {
            record.setStatus(BorrowStatus.OVERDUE);
        } else {
            record.setStatus(BorrowStatus.RETURNED);
        }

        // 3. 增加图书库存
        Book book = bookRepository.findById(record.getBookId())
                .orElseThrow(() -> new RuntimeException("图书不存在"));
        book.returnOne();
        bookRepository.save(book);

        // 4. 保存记录
        return borrowRecordRepository.save(record);
    }

    @Override
    public BorrowRecord renewBook(Long recordId) {
        // 1. 获取借阅记录
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("借阅记录不存在"));

        // 2. 检查是否可以续借
        if (!record.canRenew()) {
            throw new RuntimeException("续借次数已达上限或记录状态不允许续借");
        }

        // 3. 更新到期时间和续借次数
        record.setDueDate(record.getDueDate().plusDays(30));
        record.setRenewCount(record.getRenewCount() + 1);

        return borrowRecordRepository.save(record);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BorrowRecord> getUserBorrowRecords(Long userId, Pageable pageable) {
        return borrowRecordRepository.findByUserId(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BorrowRecord> getBookBorrowRecords(Long bookId, Pageable pageable) {
        return borrowRecordRepository.findByBookId(bookId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BorrowRecord> getOverdueRecords(Pageable pageable) {
        return borrowRecordRepository.findByStatus(BorrowStatus.OVERDUE, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canBorrow(Long userId) {
        // 获取用户当前借阅中的图书数量
        List<BorrowRecord> borrowingRecords = borrowRecordRepository
                .findByUserIdAndStatus(userId, BorrowStatus.BORROWING);

        return borrowingRecords.size() < MAX_BORROW_COUNT;
    }
}
