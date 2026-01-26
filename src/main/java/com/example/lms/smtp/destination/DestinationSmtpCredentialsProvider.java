package com.example.lms.smtp.destination;

import com.example.lms.smtp.SmtpCredentials;
import com.example.lms.smtp.SmtpCredentialsProvider;
import com.example.lms.smtp.dto.response.DestinationResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Recover;

import java.util.Map;
import java.util.Objects;

@Slf4j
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
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2.0)
    )
    @Cacheable(cacheNames = "smtpDestination")
    public SmtpCredentials get() {
        DestinationBindingCredentials binding = bindingReader.read();

        log.debug("Fetching SMTP credentials from Destination '{}'", destinationName);

        String token = oAuthTokenClient.getClientCredentialsToken(
                binding.tokenUri().toString(),
                binding.clientid(),
                binding.clientsecret()
        );

        DestinationResponse destination = destinationServiceClient.getDestination(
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

        String host = requiredString(props, "mail.host", destinationName);
        int port = requiredInt(props, "mail.port", destinationName);
        String username = requiredString(props, "mail.username", destinationName);
        String password = requiredString(props, "mail.password", destinationName);
        String from = requiredString(props, "mail.from", destinationName);

        return new SmtpCredentials(host, port, username, password, from);
    }

    private static String requiredString(Map<String, Object> props, String key, String destName) {
        Object val = props.get(key);
        if (val == null) {
            throw new IllegalStateException("Destination '" + destName + "' missing additionalProperties key: " + key);
        }
        String s = String.valueOf(val).trim();
        if (s.isBlank()) {
            throw new IllegalStateException("Destination '" + destName + "' has blank additionalProperties key: " + key);
        }
        return s;
    }

    private static int requiredInt(Map<String, Object> props, String key, String destName) {
        Object val = props.get(key);
        if (val == null) {
            throw new IllegalStateException("Destination '" + destName + "' missing additionalProperties key: " + key);
        }
        try {
            return Integer.parseInt(String.valueOf(val).trim());
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Destination '" + destName + "' key '" + key + "' is not a valid int: " + val, e
            );
        }
    }

    @SuppressWarnings("unused")
    @Recover
    public SmtpCredentials recover(Exception ex) {
        log.error(
                "Destination SMTP credentials failed after retries for destination={}",
                destinationName,
                ex
        );

        throw new IllegalStateException(
                "Cannot fetch SMTP credentials from Destination after retries: " + destinationName,
                ex
        );
    }



}
