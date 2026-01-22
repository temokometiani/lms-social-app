package com.example.lms.smtp.destination;

import com.example.lms.smtp.SmtpCredentials;
import com.example.lms.smtp.SmtpCredentialsProvider;
import com.example.lms.smtp.dto.response.DestinationResponse;

import java.util.Map;
import java.util.Objects;

public class DestinationSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final VcapServicesDestinationBindingReader bindingReader;
    private final OAuthTokenClient tokenClient;
    private final DestinationServiceClient destinationClient;
    private final String destinationName;

    public DestinationSmtpCredentialsProvider(
            VcapServicesDestinationBindingReader bindingReader,
            OAuthTokenClient tokenClient,
            DestinationServiceClient destinationClient,
            String destinationName
    ) {
        this.bindingReader = Objects.requireNonNull(bindingReader);
        this.tokenClient = Objects.requireNonNull(tokenClient);
        this.destinationClient = Objects.requireNonNull(destinationClient);
        this.destinationName = Objects.requireNonNull(destinationName);
    }

    @Override
    public SmtpCredentials get() {
        DestinationBindingCredentials binding = bindingReader.read();

        String token = tokenClient.getClientCredentialsToken(
                binding.tokenUri().toString(),
                binding.clientid(),
                binding.clientsecret()
        );

        DestinationResponse destination = destinationClient.getDestination(
                binding.destinationUri().toString(),
                token,
                destinationName
        );

        if (destination == null) {
            throw new IllegalStateException("Destination '" + destinationName + "' returned null response.");
        }

        Map<String, Object> props = destination.smtpProps();
        if (props == null) {
            throw new IllegalStateException("Destination '" + destinationName + "' has no additionalProperties.");
        }

        String host = requiredString(props, "mail.host");
        int port = requiredInt(props, "mail.port");
        String username = requiredString(props, "mail.username");
        String password = requiredString(props, "mail.password");
        String from = requiredString(props, "mail.from");

        return new SmtpCredentials(host, port, username, password, from);
    }

    private static String requiredString(Map<String, Object> props, String key) {
        Object v = props.get(key);
        if (v == null) throw new IllegalStateException("Missing destination property: " + key);
        String s = String.valueOf(v).trim();
        if (s.isBlank()) throw new IllegalStateException("Blank destination property: " + key);
        return s;
    }

    private static int requiredInt(Map<String, Object> props, String key) {
        Object v = props.get(key);
        if (v == null) throw new IllegalStateException("Missing destination property: " + key);
        try {
            return Integer.parseInt(String.valueOf(v).trim());
        } catch (Exception e) {
            throw new IllegalStateException("Invalid int for destination property '" + key + "': " + v);
        }
    }
}
