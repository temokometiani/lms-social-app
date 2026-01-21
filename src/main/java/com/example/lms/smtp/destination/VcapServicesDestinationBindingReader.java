package com.example.lms.smtp.destination;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.util.Objects;

public class VcapServicesDestinationBindingReader {

    private final ObjectMapper objectMapper;

    public VcapServicesDestinationBindingReader(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    public DestinationBindingCredentials read() {
        try {
            String vcap = System.getenv("VCAP_SERVICES");
            if (vcap == null || vcap.isBlank()) {
                throw new IllegalStateException("VCAP_SERVICES not found");
            }

            JsonNode root = objectMapper.readTree(vcap);

            JsonNode destinationArr = root.get("destination");
            if (destinationArr == null || !destinationArr.isArray() || destinationArr.isEmpty()) {
                throw new IllegalStateException("No 'destination' service binding found in VCAP_SERVICES");
            }

            JsonNode creds = destinationArr.get(0).get("credentials");

            // destination credentials
            // uri = destination service base url
            // url = xsuaa base url
            URI destinationUri = URI.create(text(creds, "uri"));
            URI tokenUri = URI.create(text(creds, "url"));

            return new DestinationBindingCredentials(
                    text(creds, "clientid"),
                    text(creds, "clientsecret"),
                    destinationUri,
                    tokenUri
            );

        } catch (Exception e) {
            throw new IllegalStateException("Failed to read Destination binding from VCAP_SERVICES", e);
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.get(field);
        if (v == null || v.isNull() || v.asText().isBlank()) {
            throw new IllegalStateException("Missing/blank field in destination credentials: " + field);
        }
        return v.asText();
    }
}
