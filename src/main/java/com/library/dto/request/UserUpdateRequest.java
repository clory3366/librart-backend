package com.library.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

/**
 * 更新用户信息请求DTO
 */
@Data
public class UserUpdateRequest {

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;

    private String realName;

    private String major;

    private String grade;

    private String avatar;

    private String interestTags;
}
