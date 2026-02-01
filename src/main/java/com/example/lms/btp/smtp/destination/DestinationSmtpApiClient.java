package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.dto.response.DestinationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.Map;
import java.util.Objects;

import static java.util.Objects.isNull;

@Slf4j
@Service
@Profile("cloud")
public class DestinationSmtpApiClient {

    private final VcapServicesDestinationBindingReader bindingReader;
    private final OAuthTokenClient oAuthTokenClient;
    private final DestinationServiceClient destinationServiceClient;
    private final String destinationName;

    public DestinationSmtpApiClient(
            VcapServicesDestinationBindingReader bindingReader,
            OAuthTokenClient oAuthTokenClient,
            DestinationServiceClient destinationServiceClient,
            @Value("${app.smtp.destination-name}") String destinationName
    ) {
        this.bindingReader = Objects.requireNonNull(bindingReader);
        this.oAuthTokenClient = Objects.requireNonNull(oAuthTokenClient);
        this.destinationServiceClient = Objects.requireNonNull(destinationServiceClient);
        this.destinationName = Objects.requireNonNull(destinationName);
    }

    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            backoff = @Backoff(delay = 500, multiplier = 2.0)
    )
    public SmtpCredentials fetchCreds() {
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

        if (isNull(destination)) {
            throw new IllegalStateException("Destination '" + destinationName + "' returned null response.");
        }

        Map<String, Object> props = destination.smtpProps();
        if (isNull(props)) {
            throw new IllegalStateException("Destination '" + destinationName + "' has no additionalProperties.");
        }

        String host = requiredString(props, "mail.host", destinationName);
        int port = requiredInt(props, "mail.port", destinationName);
        String username = requiredString(props, "mail.username", destinationName);
        String password = requiredString(props, "mail.password", destinationName);
        String from = requiredString(props, "mail.from", destinationName);

        return new SmtpCredentials(host, port, username, password, from);
    }

    @SuppressWarnings("unused")
    @Recover
    public SmtpCredentials recover(Exception ex) {
        log.error("Destination SMTP fetch failed after retries for destination={}", destinationName, ex);
        throw new IllegalStateException(
                "Cannot fetch SMTP credentials from Destination after retries: " + destinationName,
                ex
        );
    }

    private static String requiredString(Map<String, Object> props, String key, String destName) {
        Object val = props.get(key);
        if (isNull(val)) throw new IllegalStateException("Destination '" + destName + "' missing key: " + key);
        String s = String.valueOf(val).trim();
        if (s.isBlank()) throw new IllegalStateException("Destination '" + destName + "' blank key: " + key);
        return s;
    }

    private static int requiredInt(Map<String, Object> props, String key, String destName) {
        Object val = props.get(key);
        if (isNull(val)) throw new IllegalStateException("Destination '" + destName + "' missing key: " + key);
        try {
            return Integer.parseInt(String.valueOf(val).trim());
        } catch (Exception e) {
            throw new IllegalStateException("Destination '" + destName + "' key '" + key + "' not int: " + val, e);
        }
    }
}
