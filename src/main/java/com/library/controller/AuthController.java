package com.library.controller;

import com.library.dto.request.LoginRequest;
import com.library.dto.request.RegisterRequest;
import com.library.dto.response.LoginResponse;
import com.library.entity.User;
import com.library.service.UserService;
import com.library.utils.JwtUtil;
import com.library.utils.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "用户登录注册相关接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    @Operation(summary = "用户注册", description = "新用户注册账号")
    @PostMapping("/register")
    public ResponseResult<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRealName(request.getRealName());
        user.setStudentId(request.getStudentId());
        user.setMajor(request.getMajor());
        user.setGrade(request.getGrade());
        user.setInterestTags(request.getInterestTags());

        User registeredUser = userService.register(user);
        registeredUser.setPassword(null); // 不返回密码

        return ResponseResult.success("注册成功", registeredUser);
    }

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "用户登录获取Token")
    @PostMapping("/login")
    public ResponseResult<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        // 验证用户
        User user = userService.login(request.getUsername(), request.getPassword());

        // 生成Token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setRole(user.getRole().name());
        response.setUserId(user.getId());

        return ResponseResult.success("登录成功", response);
    }

    /**
     * 用户登出
     */
    @Operation(summary = "登出", description = "用户登出(前端清除Token)")
    @PostMapping("/logout")
    public ResponseResult<Void> logout() {
        // JWT是无状态的,登出由前端处理(删除Token)
        return ResponseResult.success("登出成功", null);
    }

    /**
     * 检查用户名是否可用
     */
    @Operation(summary = "检查用户名", description = "检查用户名是否已存在")
    @GetMapping("/check-username")
    public ResponseResult<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        // 返回true表示用户名可用(不存在)，false表示已被占用
        return ResponseResult.success(!exists);
    }

    /**
     * 检查邮箱是否可用
     */
    @Operation(summary = "检查邮箱", description = "检查邮箱是否已被使用")
    @GetMapping("/check-email")
    public ResponseResult<Boolean> checkEmail(@RequestParam String email) {
        boolean exists = userService.existsByEmail(email);
        // 返回true表示邮箱可用(不存在)，false表示已被占用
        return ResponseResult.success(!exists);
    }
}
