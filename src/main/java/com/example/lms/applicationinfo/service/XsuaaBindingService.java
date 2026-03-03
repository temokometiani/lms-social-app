package com.example.lms.applicationinfo.service;

import com.example.lms.applicationinfo.model.XsuaaCredentials;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class XsuaaBindingService {

    private static final String VCAP_SERVICES = "VCAP_SERVICES";
    private static final String SERVICE_LABEL = "xsuaa";
    private static final String VCAP_SERVICE_IS_EMPTY = "VCAP_SERVICES is empty. App is not running on Cloud Foundry or XSUAA not bound.";
    private static final String NO_XSUAA_FOUNDED = "No 'xsuaa' service found in VCAP_SERVICES.";
    private static final String CREDENTIALS = "credentials";
    private static final String XSUAA_NO_CREDENTIALS = "XSUAA service has no credentials in VCAP_SERVICES.";
    private static final String FAILED_TO_PARSE_XSUUA_FROM_VCAP = "Failed to parse XSUAA credentials from VCAP_SERVICES";
    private static final String MISSING_XSUAA_CREDENTIAL = "Missing XSUAA credential :";
    private static final String URL = "url";
    private static final String CLIENTID = "clientid";
    private static final String CLIENTSECRET = "clientsecret";


    private final ObjectMapper objectMapper;

    public XsuaaCredentials readCredentials() {
        String vcap = System.getenv(VCAP_SERVICES);
        if (isNull(vcap) || vcap.isBlank()) {
            throw new IllegalStateException(VCAP_SERVICE_IS_EMPTY);
        }

        try {
            JsonNode root = objectMapper.readTree(vcap);

            JsonNode xsuaaArray = root.get(SERVICE_LABEL);
            if (isNull(xsuaaArray) || !xsuaaArray.isArray() || xsuaaArray.isEmpty()) {
                throw new IllegalStateException(NO_XSUAA_FOUNDED);
            }

            JsonNode first = xsuaaArray.get(0);
            JsonNode credentials = first.get(CREDENTIALS);
            if (isNull(credentials)) {
                throw new IllegalStateException(XSUAA_NO_CREDENTIALS);
            }

            String url = text(credentials, URL);
            String clientId = text(credentials, CLIENTID);
            String clientSecret = text(credentials, CLIENTSECRET);

            return new XsuaaCredentials(url, clientId, clientSecret);

        } catch (Exception e) {
            throw new IllegalStateException(FAILED_TO_PARSE_XSUUA_FROM_VCAP, e);
        }
    }

    private String text(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (isNull(value) || value.asText().isBlank()) {
            throw new IllegalStateException(MISSING_XSUAA_CREDENTIAL + key);
        }
        return value.asText();
    }
}