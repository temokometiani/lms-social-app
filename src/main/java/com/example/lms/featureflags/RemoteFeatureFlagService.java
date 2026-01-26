package com.example.lms.featureflags;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RemoteFeatureFlagService implements FeatureFlagService {

    private final VcapServicesFeatureFlagsBindingReader bindingReader;
    private final FeatureFlagsClient client;
    private final ObjectMapper objectMapper;
    private final String pathTemplate; // example: "/api/v2/evaluate/{key}"

    public RemoteFeatureFlagService(
            VcapServicesFeatureFlagsBindingReader bindingReader,
            FeatureFlagsClient client,
            ObjectMapper objectMapper,
            String pathTemplate
    ) {
        this.bindingReader = Objects.requireNonNull(bindingReader);
        this.client = Objects.requireNonNull(client);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.pathTemplate = Objects.requireNonNull(pathTemplate);
    }

    @Override
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 300, multiplier = 2.0)
    )
    @Cacheable(cacheNames = "featureFlags", key = "#key")
    public boolean isEnabled(String key) {
        FeatureFlagsBindingCredentials c = bindingReader.read();

        String path = pathTemplate.replace("{key}", FeatureFlagsClient.encodeKey(key));
        String raw = client.getRaw(c, path);

        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("Feature Flags API returned empty response for key=" + key);
        }

        try {
            JsonNode json = objectMapper.readTree(raw);

            // SAP API response :
            // {"httpStatus":200,"featureName":"decider","type":"BOOLEAN","variation":"true"}
            return Boolean.parseBoolean(json.path("variation").asText("false"));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Feature Flags response: " + raw, e);
        }
    }

    @SuppressWarnings("unused")
    @Recover
    public boolean recover(Exception ex, String key) {
        log.error("Feature Flags failed after retries for key={}, defaulting to OFF", key, ex);
        return false; // safe default
    }

}
