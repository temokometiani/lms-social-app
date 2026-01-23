package com.example.lms.featureflags;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.util.Objects;

public class VcapServicesFeatureFlagsBindingReader {

    private final ObjectMapper objectMapper;

    public VcapServicesFeatureFlagsBindingReader(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    public FeatureFlagsBindingCredentials read() {
        try {
            String vcap = System.getenv("VCAP_SERVICES");
            if (vcap == null || vcap.isBlank()) {
                throw new IllegalStateException("VCAP_SERVICES not found");
            }

            JsonNode root = objectMapper.readTree(vcap);

            // In your VCAP: label is "feature-flags"
            JsonNode arr = root.get("feature-flags");
            if (arr == null || !arr.isArray() || arr.isEmpty()) {
                throw new IllegalStateException("No 'feature-flags' service binding found in VCAP_SERVICES");
            }

            JsonNode creds = arr.get(0).path("credentials");
            String uri = required(creds, "uri");
            String username = required(creds, "username");
            String password = required(creds, "password");

            return new FeatureFlagsBindingCredentials(
                    URI.create(uri),
                    username,
                    password
            );

        } catch (Exception e) {
            throw new IllegalStateException("Failed to read Feature Flags binding from VCAP_SERVICES", e);
        }
    }

    private static String required(JsonNode node, String key) {
        String val = node.path(key).asText(null);
        if (val == null || val.isBlank()) {
            throw new IllegalStateException("Missing/blank Feature Flags credential: " + key);
        }
        return val;
    }
}
