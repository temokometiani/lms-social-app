package com.example.lms.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@Configuration
public class CachesConfig {

    public static final String FEATURE_FLAGS_CACHE = "featureFlags";
    public static final String SMTP_DESTINATION_CACHE = "smtpDestination";
    private static final long FEATURE_FLAGS_CACHE_MAX_SIZE = 1_000;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();

        // define caches that exist
        manager.setCacheNames(List.of(FEATURE_FLAGS_CACHE, SMTP_DESTINATION_CACHE));

        // custom TTL per cache
        manager.registerCustomCache(FEATURE_FLAGS_CACHE ,
                Caffeine.newBuilder()
                        .maximumSize(FEATURE_FLAGS_CACHE_MAX_SIZE)
                        .expireAfterWrite(Duration.ofSeconds(60))
                        .build()
        );

        manager.registerCustomCache(SMTP_DESTINATION_CACHE,
                Caffeine.newBuilder()
                        .maximumSize(200)
                        .expireAfterWrite(Duration.ofMinutes(10))
                        .build()
        );

        return manager;
    }
}
