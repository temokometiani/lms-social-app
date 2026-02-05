package com.example.lms.unit;

import com.example.lms.btp.featureflags.CloudFeatureFlagsService;
import com.example.lms.btp.featureflags.FeatureFlagsClient;
import com.example.lms.btp.featureflags.FeatureFlagsProperties;
import com.example.lms.btp.featureflags.FlagDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CloudFeatureFlagsServiceTest {

    private FeatureFlagsClient client;
    private CloudFeatureFlagsService api;
    private FeatureFlagsProperties properties;

    @BeforeEach
    void setUp() {
        client = mock(FeatureFlagsClient.class);

        properties = new FeatureFlagsProperties(
                URI.create("https://feature-flags.example"),
                "u",
                "p"
        );

        api = new CloudFeatureFlagsService(properties, client);
    }

    @Test
    void returnsTrue_whenStatusIs200() {
        when(client.getByName(eq(properties), eq("decider")))
                .thenReturn(ResponseEntity.status(200).body(null));

        assertTrue(api.isEnabled("decider"));

        verify(client).getByName(eq(properties), eq("decider"));
        verifyNoMoreInteractions(client);
    }

    @Test
    void returnsFalse_whenStatusIs204() {
        when(client.getByName(eq(properties), eq("decider")))
                .thenReturn(ResponseEntity.status(204).build());

        assertFalse(api.isEnabled("decider"));

        verify(client).getByName(eq(properties), eq("decider"));
        verifyNoMoreInteractions(client);
    }

    @Test
    void parsesVariationTrue_whenStatusNot200or204_andDtoHasTrue() {
        when(client.getByName(eq(properties), eq("decider")))
                .thenReturn(ResponseEntity.status(500)
                        .body(new FlagDto(200, "decider", "BOOLEAN", "true")));

        assertTrue(api.isEnabled("decider"));
    }

    @Test
    void parsesVariationFalse_whenStatusNot200or204_andDtoHasFalse() {
        when(client.getByName(eq(properties), eq("decider")))
                .thenReturn(ResponseEntity.status(500)
                        .body(new FlagDto(200, "decider", "BOOLEAN", "false")));

        assertFalse(api.isEnabled("decider"));
    }

    @Test
    void throws_whenStatusNot200or204_andBodyNull() {
        when(client.getByName(eq(properties), eq("decider")))
                .thenReturn(ResponseEntity.status(500).body(null));

        assertThrows(IllegalStateException.class, () -> api.isEnabled("decider"));
    }

    @Test
    void throws_whenStatusNot200or204_andVariationNull() {
        when(client.getByName(eq(properties), eq("decider")))
                .thenReturn(ResponseEntity.status(500)
                        .body(new FlagDto(200, "decider", "BOOLEAN", null)));

        assertThrows(IllegalStateException.class, () -> api.isEnabled("decider"));
    }
}
