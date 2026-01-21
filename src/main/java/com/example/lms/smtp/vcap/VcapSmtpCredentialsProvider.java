package com.example.lms.smtp.vcap;

import com.example.lms.smtp.SmtpCredentials;
import com.example.lms.smtp.SmtpCredentialsProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Objects;

public final class VcapSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final ObjectMapper objectMapper;
    private final String upsInstanceName;

    // parse VCAP once (lazy)
    private volatile SmtpCredentials cached;

    public VcapSmtpCredentialsProvider(ObjectMapper objectMapper, String upsInstanceName) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
        this.upsInstanceName = Objects.requireNonNull(upsInstanceName, "upsInstanceName");
    }

    @Override
    public SmtpCredentials get() {
        // fast path
        SmtpCredentials result = cached;
        if (result != null) return result;

        synchronized (this) {
            if (cached != null) return cached;
            cached = readFromVcap();
            return cached;
        }
    }

    private SmtpCredentials readFromVcap() {
        String vcap = System.getenv("VCAP_SERVICES");
        if (vcap == null || vcap.isBlank()) {
            throw new IllegalStateException("VCAP_SERVICES is missing/blank. UPS '" + upsInstanceName + "' cannot be read.");
        }

        try {
            JsonNode root = objectMapper.readTree(vcap);
            JsonNode userProvidedArr = root.get("user-provided");

            if (userProvidedArr == null || !userProvidedArr.isArray()) {
                throw new IllegalStateException("VCAP_SERVICES has no 'user-provided' section. UPS '" + upsInstanceName + "' not found.");
            }

            JsonNode match = null;
            for (JsonNode item : userProvidedArr) {
                String name = item.path("name").asText("");
                if (upsInstanceName.equals(name)) {
                    match = item;
                    break;
                }
            }

            if (match == null) {
                throw new IllegalStateException("UPS '" + upsInstanceName + "' not found in VCAP_SERVICES user-provided bindings.");
            }

            JsonNode creds = match.get("credentials");
            if (creds == null || creds.isNull()) {
                throw new IllegalStateException("UPS '" + upsInstanceName + "' has no 'credentials' object in VCAP_SERVICES.");
            }

            String host = required(creds, "host");
            int port = requiredInt(creds, "port");
            String user = required(creds, "user");
            String password = required(creds, "password");
            String from = required(creds, "from");

            return new SmtpCredentials(host, port, user, password, from);

        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse SMTP UPS '" + upsInstanceName + "' from VCAP_SERVICES: " + e.getMessage(), e);
        }
    }

    private static String required(JsonNode creds, String key) {
        String v = creds.path(key).asText(null);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("UPS credentials missing/blank key: '" + key + "'");
        }
        return v.trim();
    }

    private static int requiredInt(JsonNode creds, String key) {
        String v = required(creds, key);
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("UPS credential '" + key + "' must be an integer, but was: '" + v + "'");
        }
    }
}
