package com.example.lms.smtp.vcap;

import com.example.lms.smtp.SmtpCredentials;
import com.example.lms.smtp.SmtpCredentialsProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Objects;

public class VcapSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final ObjectMapper objectMapper;
    private final String serviceInstanceName;

    public VcapSmtpCredentialsProvider(ObjectMapper objectMapper, String serviceInstanceName) {
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.serviceInstanceName = Objects.requireNonNull(serviceInstanceName);
    }

    @Override
    public SmtpCredentials get() {
        try {
            String vcap = System.getenv("VCAP_SERVICES");
            if (vcap == null || vcap.isBlank()) {
                throw new IllegalStateException("VCAP_SERVICES not found");
            }

            JsonNode root = objectMapper.readTree(vcap);
            JsonNode upsArr = root.get("user-provided");

            if (upsArr == null || !upsArr.isArray()) {
                throw new IllegalStateException("No 'user-provided' services found in VCAP_SERVICES");
            }

            JsonNode match = null;
            for (JsonNode item : upsArr) {
                String name = item.path("name").asText();
                if (serviceInstanceName.equals(name)) {
                    match = item;
                    break;
                }
            }

            if (match == null) {
                throw new IllegalStateException("UPS '" + serviceInstanceName + "' not found in VCAP_SERVICES");
            }

            JsonNode creds = match.get("credentials");
            if (creds == null || creds.isNull()) {
                throw new IllegalStateException("UPS '" + serviceInstanceName + "' has no credentials");
            }

            String host = required(creds, "host");
            int port = Integer.parseInt(required(creds, "port"));
            String user = required(creds, "user");
            String password = required(creds, "password");
            String from = required(creds, "from");

            return new SmtpCredentials(host, port, user, password, from);

        } catch (Exception e) {
            throw new IllegalStateException("Failed to read SMTP credentials from UPS '" + serviceInstanceName + "'", e);
        }
    }

    private static String required(JsonNode node, String key) {
        String val = node.path(key).asText(null);
        if (val == null || val.isBlank()) {
            throw new IllegalStateException("Missing/blank UPS credential: " + key);
        }
        return val;
    }
}
