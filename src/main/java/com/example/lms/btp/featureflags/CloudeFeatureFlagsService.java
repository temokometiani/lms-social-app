package com.example.lms.btp.featureflags;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class CloudeFeatureFlagsService implements FeatureFlagsService {

    private final FeatureFlagsApiClient apiClient;

    @Override
    public boolean isEnabled(String key) {
        return apiClient.isEnabled(key);
    }
}
