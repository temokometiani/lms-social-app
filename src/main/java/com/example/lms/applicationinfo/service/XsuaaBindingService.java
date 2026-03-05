package com.example.lms.applicationinfo.service;

import com.example.lms.applicationinfo.model.XsuaaCredentials;
import com.example.lms.applicationinfo.text.Text;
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




    private final ObjectMapper objectMapper;

    public XsuaaCredentials readCredentials() {
        String vcap = System.getenv(Text.VCAP_SERVICES);
        if (isNull(vcap) || vcap.isBlank()) {
            throw new IllegalStateException(Text.VCAP_SERVICE_IS_EMPTY);
        }

        try {
            JsonNode root = objectMapper.readTree(vcap);

            JsonNode xsuaaArray = root.get(Text.SERVICE_LABEL);
            if (isNull(xsuaaArray) || !xsuaaArray.isArray() || xsuaaArray.isEmpty()) {
                throw new IllegalStateException(Text.NO_XSUAA_FOUNDED);
            }

            JsonNode first = xsuaaArray.get(0);
            JsonNode credentials = first.get(Text.CREDENTIALS);
            if (isNull(credentials)) {
                throw new IllegalStateException(Text.XSUAA_NO_CREDENTIALS);
            }

            String url = text(credentials, Text.URL);
            String clientId = text(credentials, Text.CLIENTID);
            String clientSecret = text(credentials, Text.CLIENTSECRET);

            return new XsuaaCredentials(url, clientId, clientSecret);

        } catch (Exception e) {
            throw new IllegalStateException(Text.FAILED_TO_PARSE_XSUUA_FROM_VCAP, e);
        }
    }

    private String text(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (isNull(value) || value.asText().isBlank()) {
            throw new IllegalStateException(Text.MISSING_XSUAA_CREDENTIAL + key);
        }
        return value.asText();
    }
}