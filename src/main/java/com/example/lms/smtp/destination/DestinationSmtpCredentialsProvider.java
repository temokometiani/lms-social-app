package com.example.lms.smtp.destination;

import com.example.lms.smtp.SmtpCredentials;
import com.example.lms.smtp.SmtpCredentialsProvider;
import com.example.lms.smtp.dto.response.DestinationResponse;

import java.util.Map;
import java.util.Objects;

public class DestinationSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final VcapServicesDestinationBindingReader bindingReader;
    private final OAuthTokenClient oAuthTokenClient;
    private final DestinationServiceClient destinationServiceClient;
    private final String destinationName;

    public DestinationSmtpCredentialsProvider(
            VcapServicesDestinationBindingReader bindingReader,
            OAuthTokenClient oAuthTokenClient,
            DestinationServiceClient destinationServiceClient,
            String destinationName
    ) {
        this.bindingReader = Objects.requireNonNull(bindingReader);
        this.oAuthTokenClient = Objects.requireNonNull(oAuthTokenClient);
        this.destinationServiceClient = Objects.requireNonNull(destinationServiceClient);
        this.destinationName = Objects.requireNonNull(destinationName);
    }

    @Override
    public SmtpCredentials get() {

        // Read Destination service binding from VCAP
        DestinationBindingCredentials binding = bindingReader.read();

        // Get OAuth token from XSUAA
        String token = oAuthTokenClient.getClientCredentialsToken(
                binding.tokenUri().toString(),
                binding.clientid(),
                binding.clientsecret()
        );

        // Call Destination Service API
        DestinationResponse destination = destinationServiceClient.getDestination(
                binding.destinationUri().toString(),
                token,
                destinationName
        );

        Map<String, Object> props = destination.smtpProps();
        if (props == null) {
            throw new IllegalStateException(
                    "Destination '" + destinationName + "' has no additionalProperties"
            );
        }

        // Extract required SMTP properties
        String host = requiredString(props, "mail.host");
        int port = requiredInt(props, "mail.port");
        String username = requiredString(props, "mail.username");
        String password = requiredString(props, "mail.password");
        String from = requiredString(props, "mail.from");

        // 5Map into domain object
        return new SmtpCredentials(host, port, username, password, from);
    }

    // helpers

    private static String requiredString(Map<String, Object> props, String key) {
        Object val = props.get(key);
        if (val == null) {
            throw new IllegalStateException("Missing SMTP destination property: " + key);
        }
        String s = String.valueOf(val).trim();
        if (s.isBlank()) {
            throw new IllegalStateException("Blank SMTP destination property: " + key);
        }
        return s;
    }

    private static int requiredInt(Map<String, Object> props, String key) {
        Object val = props.get(key);
        if (val == null) {
            throw new IllegalStateException("Missing SMTP destination property: " + key);
        }
        try {
            return Integer.parseInt(String.valueOf(val).trim());
        } catch (Exception e) {
            throw new IllegalStateException(
                    "SMTP destination property '" + key + "' must be an integer, got: " + val
            );
        }
    }
}
