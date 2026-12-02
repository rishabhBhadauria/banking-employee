package com.banking.employee_management_service.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.NestedExceptionUtils;

/**
 * Cache settings (TTL, null handling, etc.) are configured in application.yaml
 * under spring.cache.redis.* and applied by Spring Boot's auto-configured RedisCacheManager.
 * <p>
 * Cache failures (e.g. Redis down) are logged and swallowed so requests fall back to the database.
 */
@Slf4j
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                logFailure("read", cache, key, e);
            }

            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                logFailure("write", cache, key, e);
            }

            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                logFailure("evict", cache, key, e);
            }

            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                logFailure("clear", cache, "*", e);
            }
        };
    }

    private static void logFailure(String operation, Cache cache, Object key, RuntimeException e) {
        Throwable rootCause = NestedExceptionUtils.getMostSpecificCause(e);
        log.warn("Cache unavailable: failed to {} cache '{}' key '{}' -> {}: {}. Falling back to database.",
                operation, cache.getName(), key, rootCause.getClass().getSimpleName(), rootCause.getMessage());
        log.debug("Full cache failure stack trace", e);
    }
}
