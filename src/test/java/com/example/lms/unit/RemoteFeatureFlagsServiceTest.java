package com.example.lms.unit;

import com.example.lms.btp.featureflags.FeatureFlagsApiClient;
import com.example.lms.btp.featureflags.RemoteFeatureFlagsService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RemoteFeatureFlagsServiceTest {

    @Test
    void delegatesToApiClient() {
        var api = mock(FeatureFlagsApiClient.class);
        when(api.fetchEnabled("decider")).thenReturn(true);

        var svc = new RemoteFeatureFlagsService(api);

        assertTrue(svc.isEnabled("decider"));
        verify(api).fetchEnabled("decider");
    }
}
