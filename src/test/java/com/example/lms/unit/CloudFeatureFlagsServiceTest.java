package com.example.lms.unit;

import com.example.lms.btp.featureflags.FeatureFlagsApiClient;
import com.example.lms.btp.featureflags.CloudFeatureFlagsService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CloudFeatureFlagsServiceTest {

    @Test
    void delegatesToApiClient() {
        var api = mock(FeatureFlagsApiClient.class);
        when(api.isEnabled("decider")).thenReturn(true);

        var svc = new CloudFeatureFlagsService(api);

        assertTrue(svc.isEnabled("decider"));
        verify(api).isEnabled("decider");
    }
}
