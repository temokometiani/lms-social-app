package com.example.lms.featureflags.config;

import com.example.lms.featureflags.client.FeatureFlagsClient;
import com.example.lms.featureflags.service.CloudFeatureFlagsService;
import com.example.lms.featureflags.service.FeatureFlagsService;
import com.example.lms.featureflags.service.LocalFeatureFlagsService;
import com.example.lms.featureflags.support.FeatureFlagCacheNames;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.web.client.RestClient;

import java.util.concurrent.TimeUnit;

@AutoConfiguration
@EnableCaching
@EnableRetry
@EnableConfigurationProperties(FeatureFlagsProperties.class)
public class FeatureFlagsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestClient featureFlagsRestClient() {
        return RestClient.builder().build();
    }

    @Bean
    @ConditionalOnMissingBean
    public FeatureFlagsClient featureFlagsClient(
            RestClient featureFlagsRestClient,
            FeatureFlagsProperties properties
    ) {
        return new FeatureFlagsClient(featureFlagsRestClient, properties);
    }

    @Bean(name = "featureFlagsCacheManager")
    @ConditionalOnMissingBean(name = "featureFlagsCacheManager")
    public CacheManager featureFlagsCacheManager(FeatureFlagsProperties properties) {
        CaffeineCacheManager cacheManager =
                new CaffeineCacheManager(FeatureFlagCacheNames.FEATURE_FLAGS);

        cacheManager.setCaffeine(
                Caffeine.newBuilder()
                        .maximumSize(properties.getMaximumSize())
                        .expireAfterWrite(properties.getExpireAfterWriteSeconds(), TimeUnit.SECONDS)
        );

        return cacheManager;
    }

    @Bean
    @ConditionalOnProperty(
            prefix = "lms.feature-flags",
            name = "enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    public FeatureFlagsService cloudFeatureFlagsService(FeatureFlagsClient featureFlagsClient) {
        return new CloudFeatureFlagsService(featureFlagsClient);
    }

    @Bean
    @ConditionalOnMissingBean(FeatureFlagsService.class)
    public FeatureFlagsService localFeatureFlagsService() {
        return new LocalFeatureFlagsService();
    }
}