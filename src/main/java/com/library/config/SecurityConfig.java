package com.library.config;

import com.library.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 配置安全过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用 CSRF（因为使用 JWT）
                .csrf(csrf -> csrf.disable())

                // 配置会话管理为无状态
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 配置请求授权规则
                .authorizeHttpRequests(auth -> auth
                        // ========== Swagger 相关路径（必须放行）==========
                        .requestMatchers(
                                "/swagger-ui/**",           // Swagger UI 资源
                                "/swagger-ui.html",         // Swagger UI 页面
                                "/v3/api-docs/**",          // OpenAPI 文档
                                "/swagger-resources/**",    // Swagger 资源
                                "/webjars/**"               // Swagger 依赖的 webjars
                        ).permitAll()

                        // ========== 认证相关路径（无需登录）==========
                        .requestMatchers("/auth/**").permitAll()  // 放行所有 /auth 下的接口

                        // ========== 公开的图书查询接口 ==========
                        .requestMatchers(HttpMethod.GET,
                                "/books/**",                // 图书浏览
                                "/categories/**",           // 分类浏览
                                "/tags/**"                  // 标签浏览
                        ).permitAll()

                        // ========== 其他所有请求都需要认证 ==========
                        .anyRequest().authenticated()
                )

                // 添加 JWT 过滤器
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 密码编码器Bean
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器Bean
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
