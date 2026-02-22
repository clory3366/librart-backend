package com.library.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI 配置类
 */
@Configuration
public class SwaggerConfig {

    /**
     * 配置 OpenAPI 文档
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 配置 JWT 认证
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("请输入 JWT Token，格式：Bearer {token}")
                        )
                )
                // 全局应用 JWT 认证
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))

                // 配置 API 文档信息
                .info(new Info()
                        .title("智能图书馆推荐系统 API")
                        .description("""
                    # 智能图书馆推荐系统后端API文档
                    
                    ## 功能模块
                    - 用户认证：注册、登录、个人中心
                    - 图书管理：增删改查、搜索、分类
                    - 借阅管理：借书、还书、续借
                    - 评分评论：评价图书、查看评论
                    - 收藏功能：收藏/取消收藏图书
                    - 智能推荐：基于协同过滤的个性化推荐
                    
                    ## 使用说明
                    1. 先调用登录接口获取 Token
                    2. 点击右上角 🔓 Authorize 按钮
                    3. 输入 `你的token`
                    4. 点击 Authorize 确认
                    5. 现在可以调用需要认证的接口了
                    
                    ## 测试账号
                    - 管理员：admin / 123456
                    - 普通用户：自行注册
                    """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("clory")
                                .url("https://github.com/yourusername/library-system")
                        )
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")
                        )
                );
    }
}
