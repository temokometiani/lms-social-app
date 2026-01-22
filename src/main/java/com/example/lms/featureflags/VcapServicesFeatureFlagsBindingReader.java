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

            JsonNode ffArr = root.get("feature-flags");
            if (ffArr == null || !ffArr.isArray() || ffArr.isEmpty()) {
                throw new IllegalStateException("No 'feature-flags' service binding found in VCAP_SERVICES");
            }

            JsonNode creds = ffArr.get(0).path("credentials");
            URI uri = URI.create(required(creds, "uri"));
            String username = required(creds, "username");
            String password = required(creds, "password");

            return new FeatureFlagsBindingCredentials(uri, username, password);

        } catch (Exception e) {
            throw new IllegalStateException("Failed to read Feature Flags binding from VCAP_SERVICES", e);
        }
    }

    private static String required(JsonNode node, String field) {
        String val = node.path(field).asText(null);
        if (val == null || val.isBlank()) {
            throw new IllegalStateException("Missing/blank feature-flags credential: " + field);
        }
        return val;
    }
}
