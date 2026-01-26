package com.example.lms.unit;

import com.example.lms.featureflags.FeatureFlagsBindingCredentials;
import com.example.lms.featureflags.FeatureFlagsClient;
import com.example.lms.featureflags.RemoteFeatureFlagService;
import com.example.lms.featureflags.VcapServicesFeatureFlagsBindingReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RemoteFeatureFlagServiceTest {

    @Test
    void returnsTrue_whenVariationIsTrueString() {
        var reader = mock(VcapServicesFeatureFlagsBindingReader.class);
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(reader.read()).thenReturn(new FeatureFlagsBindingCredentials(
                java.net.URI.create("https://feature-flags.example"),
                "u", "p"
        ));
        when(client.getRaw(any(), anyString()))
                .thenReturn("{\"httpStatus\":200,\"featureName\":\"decider\",\"type\":\"BOOLEAN\",\"variation\":\"true\"}");

        var svc = new RemoteFeatureFlagService(reader, client, om, "/api/v2/evaluate/{key}");

        assertTrue(svc.isEnabled("decider"));

        verify(client, times(1)).getRaw(any(), contains("/api/v2/evaluate/"));
    }

    @Test
    void returnsFalse_whenVariationIsFalse() {
        var reader = mock(VcapServicesFeatureFlagsBindingReader.class);
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(reader.read()).thenReturn(new FeatureFlagsBindingCredentials(
                java.net.URI.create("https://feature-flags.example"),
                "u", "p"
        ));
        when(client.getRaw(any(), anyString()))
                .thenReturn("{\"variation\":\"false\"}");

        var svc = new RemoteFeatureFlagService(reader, client, om, "/api/v2/evaluate/{key}");

        assertFalse(svc.isEnabled("decider"));
    }

    @Test
    void throws_whenRawIsBlank() {
        var reader = mock(VcapServicesFeatureFlagsBindingReader.class);
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(reader.read()).thenReturn(new FeatureFlagsBindingCredentials(
                java.net.URI.create("https://feature-flags.example"),
                "u", "p"
        ));
        when(client.getRaw(any(), anyString())).thenReturn("   ");

        var svc = new RemoteFeatureFlagService(reader, client, om, "/api/v2/evaluate/{key}");

        var ex = assertThrows(IllegalStateException.class, () -> svc.isEnabled("decider"));
        assertTrue(ex.getMessage().contains("empty response"));
    }

    @Test
    void returnsFalse_whenVariationMissing() {
        var reader = mock(VcapServicesFeatureFlagsBindingReader.class);
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(reader.read()).thenReturn(new FeatureFlagsBindingCredentials(
                java.net.URI.create("https://feature-flags.example"),
                "u", "p"
        ));
        when(client.getRaw(any(), anyString())).thenReturn("{\"httpStatus\":200}");

        var svc = new RemoteFeatureFlagService(reader, client, om, "/api/v2/evaluate/{key}");

        assertFalse(svc.isEnabled("decider"));
    }
}
