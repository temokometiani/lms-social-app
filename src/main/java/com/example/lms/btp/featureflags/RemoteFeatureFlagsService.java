package com.example.lms.btp.featureflags;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
public class RemoteFeatureFlagsService implements FeatureFlagsService {

    private final FeatureFlagsApiClient apiClient;

    public RemoteFeatureFlagsService(FeatureFlagsApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    @Cacheable(cacheNames = "featureFlags", key = "#key")
    public boolean isEnabled(String key) {
        return apiClient.fetchEnabled(key);
    }
}
