package com.example.lms.btp.destination;

import com.example.lms.btp.smtp.SmtpCredentials;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class DestinationService {

    private final DestinationSmtpApiClient apiClient;

    @Value("${app.smtp.destination-name}")
    private String destinationName;

    @Cacheable(cacheNames = "smtpDestination")
    public SmtpCredentials fetchCredentials() {
        return apiClient.getByName(destinationName);
    }
}
