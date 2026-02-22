package com.library.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "browse_history")
@Data
public class BrowseHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "browse_duration")
    private Integer browseDuration = 0;

    @Column(name = "browse_date")
    private LocalDateTime browseDate = LocalDateTime.now();


}
