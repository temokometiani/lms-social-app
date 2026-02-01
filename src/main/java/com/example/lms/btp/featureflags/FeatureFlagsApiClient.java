package com.example.lms.btp.featureflags;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.Objects;

import static java.util.Objects.isNull;

@Slf4j
@Service
@Profile("cloud")
public class FeatureFlagsApiClient {

    private final FeatureFlagsProperties properties;
    private final FeatureFlagsClient client;
    private final ObjectMapper objectMapper;
    private final String pathTemplate;

    public FeatureFlagsApiClient(
            FeatureFlagsProperties properties,
            FeatureFlagsClient client,
            ObjectMapper objectMapper,
            @Value("${app.smtp.feature-flags-path:/api/v2/evaluate/{key}}") String pathTemplate
    ) {
        this.properties = Objects.requireNonNull(properties);
        this.client = Objects.requireNonNull(client);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.pathTemplate = Objects.requireNonNull(pathTemplate);
    }

    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            backoff = @Backoff(delay = 300, multiplier = 2.0)
    )
    public boolean fetchEnabled(String key) {
        String path = pathTemplate.replace("{key}", FeatureFlagsClient.encodeKey(key));

        ResponseEntity<String> response = client.getRawResponse(properties, path);
        int status = response.getStatusCode().value();

        // status-based
        if (status == 200) return true;
        if (status == 204) return false;

        String body = response.getBody();
        if (isNull(body) || body.isBlank()) {
            throw new IllegalStateException("Unexpected status=" + status + " with empty body for key=" + key);
        }

        try {
            FeatureFlagsEvaluateResponse dto =
                    objectMapper.readValue(body, FeatureFlagsEvaluateResponse.class);

            return Boolean.parseBoolean(dto.variation());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Feature Flags response: " + body, e);
        }
    }

    @SuppressWarnings("unused")
    @Recover
    public boolean recover(Exception ex, String key) {
        log.error("Feature Flags failed after retries for key={}, defaulting to OFF", key, ex);
        return false;
    }
}
