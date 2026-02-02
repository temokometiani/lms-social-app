package com.example.lms.btp.featureflags;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Slf4j
@Service
@Profile("cloud")
@RequiredArgsConstructor
public class FeatureFlagsApiClient {

    private final FeatureFlagsProperties properties;
    private final FeatureFlagsClient client;

    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            backoff = @Backoff(delay = 300, multiplier = 2.0)
    )
    public boolean isEnabled(String key) {
        ResponseEntity<FlagDto> response = client.getByName(properties, key);
        int status = response.getStatusCode().value();

        if (status == 200) return true;
        if (status == 204) return false;

        FlagDto dto = response.getBody();
        if (dto == null || dto.variation() == null) {
            throw new IllegalStateException("Unexpected status=" + status + " with empty body for key=" + key);
        }

        return Boolean.parseBoolean(dto.variation());
    }

    @Recover
    public boolean recover(Exception ex, String key) {
        log.error("Feature Flags failed after retries for key={}, defaulting to OFF", key, ex);
        return false;
    }
}
