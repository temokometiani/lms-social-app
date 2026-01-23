package com.example.lms.featureflags;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Objects;

public class RemoteFeatureFlagService implements FeatureFlagService {

    private final VcapServicesFeatureFlagsBindingReader bindingReader;
    private final FeatureFlagsClient client;
    private final ObjectMapper objectMapper;
    private final String pathTemplate; // e.g. "/api/v2/evaluate/{key}"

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
        FeatureFlagsBindingCredentials c = bindingReader.read();

        String path = pathTemplate.replace("{key}", FeatureFlagsClient.encodeKey(key));
        String raw = client.getRaw(c, path);

        try {
            JsonNode json = objectMapper.readTree(raw);
            // SAP Feature Flags: variation is "true"/"false"
            return Boolean.parseBoolean(json.path("variation").asText("false"));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Feature Flags response: " + raw, e);
        }
    }
}
