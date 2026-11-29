package com.banking.employee_management_service.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Cache settings (TTL, null handling, etc.) are configured in application.yaml
 * under spring.cache.redis.* and applied by Spring Boot's auto-configured RedisCacheManager.
 */
@Configuration
@EnableCaching
@Deprecated
public class CacheConfig {
}
