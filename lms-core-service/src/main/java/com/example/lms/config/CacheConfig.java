package com.example.lms.config;

import com.example.lms.config.properties.CacheProperties;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@EnableCaching
@Configuration
@RequiredArgsConstructor
public class CacheConfig {

    public static final String FEATURE_FLAGS_CACHE = "featureFlags";
    public static final String SMTP_DESTINATION_CACHE = "smtpDestination";

    private final CacheProperties properties;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();

        manager.registerCustomCache(
                FEATURE_FLAGS_CACHE,
                Caffeine.newBuilder()
                        .maximumSize(properties.featureFlags().maximumSize())
                        .expireAfterWrite(
                                Duration.ofSeconds(
                                        properties.featureFlags().expireAfterWriteSeconds()
                                )
                        )
                        .build()
        );

        manager.registerCustomCache(
                SMTP_DESTINATION_CACHE,
                Caffeine.newBuilder()
                        .maximumSize(properties.smtpDestination().maximumSize())
                        .expireAfterWrite(
                                Duration.ofMinutes(
                                        properties.smtpDestination().expireAfterWriteMinutes()
                                )
                        )
                        .build()
        );

        return manager;
    }
}
