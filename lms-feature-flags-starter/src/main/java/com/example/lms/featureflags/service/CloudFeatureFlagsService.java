package com.example.lms.featureflags.service;

import com.example.lms.featureflags.client.FeatureFlagsClient;
import com.example.lms.featureflags.dto.FlagDto;
import com.example.lms.featureflags.support.FeatureFlagCacheNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.Optional;
@Slf4j
@RequiredArgsConstructor
public class CloudFeatureFlagsService implements FeatureFlagsService {

    private final FeatureFlagsClient client;

    @Override
    @Cacheable(cacheNames = FeatureFlagCacheNames.FEATURE_FLAGS, key = "#key")
    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            backoff = @Backoff(delay = 300, multiplier = 2.0)
    )
    public boolean isEnabled(String key) {
        ResponseEntity<FlagDto> response = client.getByKey(key);
        HttpStatusCode status = response.getStatusCode();

        if (status.is2xxSuccessful()) {
            return true;
        } else if (status.value() == HttpStatus.NO_CONTENT.value()) {
            return false;
        } else {
            return Optional.ofNullable(response.getBody())
                    .map(FlagDto::variation)
                    .map(Boolean::parseBoolean)
                    .orElseThrow(() -> new IllegalStateException(
                            "Unexpected status=%s with empty body for key=%s".formatted(status, key)
                    ));
        }
    }

    @Recover
    public boolean recover(Exception ex, String key) {
        log.error("Feature Flags failed after retries for key={}, defaulting to OFF", key, ex);
        return false;
    }
}