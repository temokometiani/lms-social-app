package com.example.lms.applicationinfo.service;

import com.example.lms.applicationinfo.model.XsuaaCredentials;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Iterator;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class XsuaaBindingService {

    private static final String VCAP_SERVICES = "VCAP_SERVICES";
    private static final String SERVICE_LABEL = "xsuaa";

    private final ObjectMapper objectMapper;

    public XsuaaCredentials readCredentials() {
        String vcap = System.getenv(VCAP_SERVICES);
        if (isNull(vcap) || vcap.isBlank()) {
            throw new IllegalStateException("VCAP_SERVICES is empty. App is not running on Cloud Foundry or XSUAA not bound.");
        }

        try {
            JsonNode root = objectMapper.readTree(vcap);

            JsonNode xsuaaArray = root.get(SERVICE_LABEL);
            if (isNull(xsuaaArray) || !xsuaaArray.isArray() || xsuaaArray.isEmpty()) {
                throw new IllegalStateException("No 'xsuaa' service found in VCAP_SERVICES.");
            }

            JsonNode first = xsuaaArray.get(0);
            JsonNode creds = first.get("credentials");
            if (isNull(creds)) {
                throw new IllegalStateException("XSUAA service has no credentials in VCAP_SERVICES.");
            }

            String url = text(creds, "url");
            String clientId = text(creds, "clientid");
            String clientSecret = text(creds, "clientsecret");

            return new XsuaaCredentials(url, clientId, clientSecret);

        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse XSUAA credentials from VCAP_SERVICES", e);
        }
    }

    private String text(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (isNull(value) || value.asText().isBlank()) {
            throw new IllegalStateException("Missing XSUAA credential: " + key);
        }
        return value.asText();
    }
}