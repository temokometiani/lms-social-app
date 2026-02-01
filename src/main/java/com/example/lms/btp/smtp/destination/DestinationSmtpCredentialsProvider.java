package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.SmtpCredentialsProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@Profile("cloud")
public class DestinationSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final DestinationSmtpApiClient apiClient;

    public DestinationSmtpCredentialsProvider(DestinationSmtpApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    @Cacheable(cacheNames = "smtpDestination")
    public SmtpCredentials get() {
        return apiClient.fetchCreds();
    }
}

