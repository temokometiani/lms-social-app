package com.example.lms.btp.destination;

import com.example.lms.btp.destination.dto.DestinationConfigurationDto;
import com.example.lms.btp.destination.dto.DestinationCreateRequest;
import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.util.text.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("cloud")
@RequiredArgsConstructor
public class SubscriberDestinationProvisioningService {

    private final DestinationSmtpApiClient destinationSmtpApiClient;
    private final DestinationServiceClient destinationServiceClient;
    private final DestinationServiceProperties destinationServiceProperties;
    private final OAuthTokenClient oAuthTokenClient;

    public void createSubscriberSmtpDestination(String destinationName) {
        log.info("Creating subscriber SMTP destination: name={}", destinationName);

        SmtpCredentials providerCredentials =
                destinationSmtpApiClient.getProviderDestinationByName(destinationName);

        String subscriberToken = oAuthTokenClient.getSubscriberToken();

        DestinationConfigurationDto configuration = new DestinationConfigurationDto();
        configuration.setName(destinationName);
        configuration.setType(HttpConstants .HTTP);
        configuration.setProxyType(HttpConstants .INTERNET);
        configuration.setAuthentication(HttpConstants .NO_AUTHENTICATION);
        configuration.setHost(providerCredentials.host());
        configuration.setPort(providerCredentials.port());
        configuration.setUsername(providerCredentials.username());
        configuration.setPassword(providerCredentials.password());
        configuration.setFrom(providerCredentials.from());

        DestinationCreateRequest request = new DestinationCreateRequest(configuration);

        destinationServiceClient.createDestination(
                destinationServiceProperties.uri(),
                subscriberToken,
                request
        );

        log.info("Subscriber SMTP destination created: name={}", destinationName);
    }

    public void deleteSubscriberSmtpDestination(String destinationName) {
        log.info("Deleting subscriber SMTP destination: name={}", destinationName);

        String subscriberToken = oAuthTokenClient.getSubscriberToken();

        destinationServiceClient.deleteDestination(
                destinationServiceProperties.uri(),
                subscriberToken,
                destinationName
        );

        log.info("Subscriber SMTP destination deleted: name={}", destinationName);
    }
}