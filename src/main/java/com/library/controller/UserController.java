package com.library.controller;

import com.library.dto.request.UserUpdateRequest;
import com.library.dto.response.UserInfoResponse;
import com.library.entity.User;
import com.library.service.UserService;
import com.library.utils.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/*用户管理控制器*/
@Tag(name = "用户管理", description = "用户信息管理")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取当前用户信息", description = "获取登录用户的个人信息")
    @GetMapping("/me")
    public ResponseResult<UserInfoResponse> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);

        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        response.setRole(user.getRole().name());

        return ResponseResult.success(response);
    }

    @Operation(summary = "更新当前用户信息", description = "更新登录用户的个人信息")
    @PutMapping("/me")
    public ResponseResult<UserInfoResponse> updateCurrentUser(
            Authentication authentication,
            @Valid @RequestBody UserUpdateRequest request) {

        String username = authentication.getName();
        User currentUser = userService.getUserByUsername(username);

        // 构建更新对象
        User updateUser = new User();
        BeanUtils.copyProperties(request, updateUser);

        // 更新用户
        User updatedUser = userService.updateUser(currentUser.getId(), updateUser);

        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(updatedUser, response);
        response.setRole(updatedUser.getRole().name());

        return ResponseResult.success("更新成功", response);
    }

    @Operation(summary = "根据ID获取用户", description = "管理员查看用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<UserInfoResponse> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);

        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        response.setRole(user.getRole().name());

        return ResponseResult.success(response);
    }

    @Operation(summary = "分页查询用户", description = "管理员查看所有用户列表")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Page<UserInfoResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<User> users = userService.getAllUsers(PageRequest.of(page, size));

        Page<UserInfoResponse> response = users.map(user -> {
            UserInfoResponse dto = new UserInfoResponse();
            BeanUtils.copyProperties(user, dto);
            dto.setRole(user.getRole().name());
            return dto;
        });

        return ResponseResult.success(response);
    }

    @Operation(summary = "删除用户", description = "管理员删除用户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseResult.success("删除成功");
    }
}
