package com.example.lms.unit;

import com.example.lms.config.CacheConfig;
import com.example.lms.config.properties.CacheProperties;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;

import static org.assertj.core.api.Assertions.assertThat;

class CacheConfigTest {

    @Test
    void cacheManager_registersExpectedCaches() {
        CacheProperties props = new CacheProperties(
                new CacheProperties.FeatureFlags(100, 10),
                new CacheProperties.SmtpDestination(200, 5)
        );

        CacheConfig config = new CacheConfig(props);

        CacheManager cacheManager = config.cacheManager();

        assertThat(cacheManager).isInstanceOf(CaffeineCacheManager.class);

        assertThat(cacheManager.getCache(CacheConfig.FEATURE_FLAGS_CACHE)).isNotNull();
        assertThat(cacheManager.getCache(CacheConfig.SMTP_DESTINATION_CACHE)).isNotNull();
    }
}