package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.SmtpCredentials;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class DestinationService {

    private final DestinationSmtpApiClient apiClient;

    @Cacheable(cacheNames = "smtpDestination")
    public SmtpCredentials fetchCredentials() {
        return apiClient.fetchFromDestination();
    }
}
