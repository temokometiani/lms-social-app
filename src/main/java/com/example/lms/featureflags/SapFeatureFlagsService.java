//package com.example.lms.featureflags;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import java.util.Objects;
//
//public class SapFeatureFlagsService implements FeatureFlagService {
//
//    private final VcapServicesFeatureFlagsBindingReader bindingReader;
//    private final FeatureFlagsClient client;
//    private final ObjectMapper objectMapper;
//
//    public SapFeatureFlagsService(
//            VcapServicesFeatureFlagsBindingReader bindingReader,
//            FeatureFlagsClient client,
//            ObjectMapper objectMapper
//    ) {
//        this.bindingReader = Objects.requireNonNull(bindingReader);
//        this.client = Objects.requireNonNull(client);
//        this.objectMapper = Objects.requireNonNull(objectMapper);
//    }
//
//    @Override
//    public boolean isEnabled(String key) {
//        FeatureFlagsBindingCredentials c = bindingReader.read();
//
//        String raw = client.getRaw(c, key);
//
//        try {
//            JsonNode json = objectMapper.readTree(raw);
//            return json.path("variation").asBoolean(false);
//        } catch (Exception e) {
//            throw new IllegalStateException(
//                    "Failed to parse Feature Flags response: " + raw, e
//            );
//        }
//    }
//
//    private boolean parseEnabled(String rawJson, String key) {
//        try {
//            JsonNode json = objectMapper.readTree(rawJson);
//
//            // common shapes:
//            // { "enabled": true }
//            // { "value": true }
//            JsonNode enabled = json.get("enabled");
//            if (enabled != null && enabled.isBoolean()) return enabled.asBoolean();
//
//            JsonNode value = json.get("value");
//            if (value != null && value.isBoolean()) return value.asBoolean();
//
//            throw new IllegalStateException(
//                    "Feature Flags response doesn't contain boolean 'enabled' or 'value' for key=" + key + ". Raw=" + rawJson
//            );
//        } catch (Exception e) {
//            throw new IllegalStateException("Failed to parse Feature Flags response for key=" + key + ". Raw=" + rawJson, e);
//        }
//    }
//}
