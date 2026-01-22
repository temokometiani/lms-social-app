package com.example.lms.featureflags;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Objects;

public class RemoteFeatureFlagService implements FeatureFlagService {

    private final VcapServicesFeatureFlagsBindingReader bindingReader;
    private final FeatureFlagsClient client;
    private final ObjectMapper objectMapper;


     //  /api/v1/flags/{key}

    private final String pathTemplate;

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
    public boolean isEnabled(String key) {
        FeatureFlagsBindingCredentials binding = bindingReader.read();

        String path = pathTemplate.replace("{key}", key);

        String raw = client.getRaw(
                binding.uri().toString(),
                path,
                binding.username(),
                binding.password()
        );

        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("Feature flags API returned empty response for key=" + key);
        }

        return parseEnabled(raw, key);
    }

    private boolean parseEnabled(String rawJson, String key) {
        try {
            JsonNode json = objectMapper.readTree(rawJson);

            JsonNode enabled =
                    json.get("enabled") != null ? json.get("enabled")
                            : json.path("flag").get("enabled") != null ? json.path("flag").get("enabled")
                            : json.get("value") != null ? json.get("value")
                            : null;

            if (enabled == null || enabled.isNull()) {
                throw new IllegalStateException("Cannot find 'enabled' (or 'value') in feature flag response for key=" + key
                        + ". Raw=" + rawJson);
            }

            return enabled.asBoolean();

        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse feature flag response for key=" + key + ". Raw=" + rawJson, e);
        }
    }
}
