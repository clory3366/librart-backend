package com.library.dto.response;

import com.library.entity.BorrowRecord.BorrowStatus;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 借阅记录响应DTO
 */
@Data
public class BorrowResponse {

    private Long id;
    private Long userId;
    private String username;
    private Long bookId;
    private String bookTitle;
    private String bookCover;
    private LocalDateTime borrowDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private Integer renewCount;
    private BorrowStatus status;
    private LocalDateTime createdAt;
}
