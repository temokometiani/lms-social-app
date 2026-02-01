package com.example.lms.btp.smtp.destination;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Objects;
import java.util.function.Supplier;

import static java.util.Objects.isNull;

@Component
@Profile("cloud")
public class VcapServicesDestinationBindingReader {

    private final ObjectMapper objectMapper;
    private final Supplier<String> vcapSupplier;

    // Spring uses this constructor automatically
    @Autowired
    public VcapServicesDestinationBindingReader(ObjectMapper objectMapper) {
        this(objectMapper, () -> System.getenv("VCAP_SERVICES"));
    }

    // for unit tests
    public VcapServicesDestinationBindingReader(ObjectMapper objectMapper, Supplier<String> vcapSupplier) {
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.vcapSupplier = Objects.requireNonNull(vcapSupplier);
    }

    public DestinationBindingCredentials read() {
        try {
            String vcap = vcapSupplier.get();
            if (isNull(vcap) || vcap.isBlank()) {
                throw new IllegalStateException("VCAP_SERVICES not found");
            }

            JsonNode root = objectMapper.readTree(vcap);

            JsonNode destinationArr = root.get("destination");
            if (isNull(destinationArr) || !destinationArr.isArray() || destinationArr.isEmpty()) {
                throw new IllegalStateException("No 'destination' service binding found in VCAP_SERVICES");
            }

            JsonNode creds = destinationArr.get(0).path("credentials");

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
        String val = node.path(field).asText(null);
        if (isNull(val)  || val.isBlank()) {
            throw new IllegalStateException("Missing/blank field in destination credentials: " + field);
        }
        return val;
    }
}
