package com.example.lms.unit;

import com.example.lms.btp.featureflags.FeatureFlagsApiClient;
import com.example.lms.btp.featureflags.FeatureFlagsClient;
import com.example.lms.btp.featureflags.FeatureFlagsProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FeatureFlagsApiClientTest {

    @Test
    void returnsTrue_whenStatusIs200() {
        var properties = new FeatureFlagsProperties(URI.create("https://feature-flags.example"), "u", "p");
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(client.getRawResponse(eq(properties), anyString()))
                .thenReturn(ResponseEntity.status(200).body(""));

        var api = new FeatureFlagsApiClient(properties, client, om, "/api/v2/evaluate/{key}");

        assertTrue(api.fetchEnabled("decider"));

        verify(client).getRawResponse(eq(properties), contains("/api/v2/evaluate/"));
    }

    @Test
    void returnsFalse_whenStatusIs204() {
        var properties = new FeatureFlagsProperties(URI.create("https://feature-flags.example"), "u", "p");
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(client.getRawResponse(eq(properties), anyString()))
                .thenReturn(ResponseEntity.status(204).build());

        var api = new FeatureFlagsApiClient(properties, client, om, "/api/v2/evaluate/{key}");

        assertFalse(api.fetchEnabled("decider"));
    }

    @Test
    void fallback_parsesBody_whenStatusNot200or204_andBodyHasVariationTrue() {
        var properties = new FeatureFlagsProperties(URI.create("https://feature-flags.example"), "u", "p");
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        // any non-200/204 status triggers fallback
        when(client.getRawResponse(eq(properties), anyString()))
                .thenReturn(ResponseEntity.status(500)
                        .body("{\"httpStatus\":200,\"featureName\":\"decider\",\"type\":\"BOOLEAN\",\"variation\":\"true\"}"));

        var api = new FeatureFlagsApiClient(properties, client, om, "/api/v2/evaluate/{key}");

        assertTrue(api.fetchEnabled("decider"));
    }

    @Test
    void fallback_returnsFalse_whenVariationMissing() {
        var properties = new FeatureFlagsProperties(URI.create("https://feature-flags.example"), "u", "p");
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(client.getRawResponse(eq(properties), anyString()))
                .thenReturn(ResponseEntity.status(500).body("{\"httpStatus\":200}"));

        var api = new FeatureFlagsApiClient(properties, client, om, "/api/v2/evaluate/{key}");

        assertFalse(api.fetchEnabled("decider"));
    }

    @Test
    void throws_whenUnexpectedStatus_andBodyBlank() {
        var properties = new FeatureFlagsProperties(URI.create("https://feature-flags.example"), "u", "p");
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(client.getRawResponse(eq(properties), anyString()))
                .thenReturn(ResponseEntity.status(500).body("   "));

        var api = new FeatureFlagsApiClient(properties, client, om, "/api/v2/evaluate/{key}");

        assertThrows(IllegalStateException.class, () -> api.fetchEnabled("decider"));
    }

    @Test
    void usesEncodedKey_inPath() {
        var properties = new FeatureFlagsProperties(URI.create("https://feature-flags.example"), "u", "p");
        var client = mock(FeatureFlagsClient.class);
        var om = new ObjectMapper();

        when(client.getRawResponse(eq(properties), anyString()))
                .thenReturn(ResponseEntity.status(200).body(""));

        var api = new FeatureFlagsApiClient(properties, client, om, "/api/v2/evaluate/{key}");

        assertTrue(api.fetchEnabled("a b"));

        verify(client).getRawResponse(eq(properties), contains("/api/v2/evaluate/a%20b"));
    }
}
