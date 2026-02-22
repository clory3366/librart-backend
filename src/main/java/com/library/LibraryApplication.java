package com.library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 智能图书馆推荐系统启动类
 */
@SpringBootApplication
@EnableJpaAuditing   // 启用JPA审计（自动填充 createdAt、updatedAt 等字段）
@EnableCaching       // 启用Spring缓存注解（@Cacheable、@CacheEvict 生效）
@EnableAsync         // 启用异步方法（@Async 生效，用于异步刷新推荐）
public class LibraryApplication {

	public static void main(String[] args) {
		SpringApplication.run(LibraryApplication.class, args);

		System.out.println("""
                
                ================================================
                 📚  智能图书馆推荐系统启动成功！
                ================================================
                 🌐  Swagger 文档  : http://localhost:8080/api/swagger-ui.html
                 📖  API 文档      : http://localhost:8080/api/v3/api-docs
                 🔐  管理员账号    : admin / admin123
                ================================================
                """);
	}
}
