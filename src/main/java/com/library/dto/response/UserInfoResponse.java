package com.library.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息响应DTO
 */
@Data
public class UserInfoResponse {

    private Long id;

    private String username;

    private String email;

    private String phone;

    private String realName;

    private String studentId;

    private String major;

    private String grade;

    private String role;

    private String avatar;

    private String interestTags;

    private LocalDateTime createdAt;
}
