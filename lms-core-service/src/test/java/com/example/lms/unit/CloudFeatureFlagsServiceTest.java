//package com.example.lms.unit;
//
//import com.example.lms.btp.featureflags.CloudFeatureFlagsService;
//import com.example.lms.btp.featureflags.FeatureFlagsClient;
//import com.example.lms.btp.featureflags.FeatureFlagsProperties;
//import com.example.lms.btp.featureflags.FlagDto;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.http.ResponseEntity;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
//class CloudFeatureFlagsServiceTest {
//
//    private FeatureFlagsClient client;
//    private CloudFeatureFlagsService service;
//    private FeatureFlagsProperties properties;
//
//    @BeforeEach
//    void setUp() {
//        client = mock(FeatureFlagsClient.class);
//
//        properties = new FeatureFlagsProperties(
//                "https://feature-flags.example",
//                "u",
//                "p"
//        );
//
//        service = new CloudFeatureFlagsService(properties, client);
//    }
//
//    @Test
//    void returnsTrue_whenStatusIs200() {
//        when(client.getByKey(eq(properties), eq("decider")))
//                .thenReturn(ResponseEntity.ok(null));
//
//        assertTrue(service.isEnabled("decider"));
//
//        verify(client).getByKey(eq(properties), eq("decider"));
//        verifyNoMoreInteractions(client);
//    }
//
//    @Test
//    void returnsFalse_whenStatusIs204() {
//        when(client.getByKey(eq(properties), eq("decider")))
//                .thenReturn(ResponseEntity.noContent().build());
//
//        assertFalse(service.isEnabled("decider"));
//
//        verify(client).getByKey(eq(properties), eq("decider"));
//        verifyNoMoreInteractions(client);
//    }
//
//    @Test
//    void parsesVariationTrue_whenStatusIsNot200or204_andDtoVariationIsTrue() {
//        when(client.getByKey(eq(properties), eq("decider")))
//                .thenReturn(ResponseEntity.status(500)
//                        .body(new FlagDto(200, "decider", "BOOLEAN", "true")));
//
//        assertTrue(service.isEnabled("decider"));
//
//        verify(client).getByKey(eq(properties), eq("decider"));
//        verifyNoMoreInteractions(client);
//    }
//
//    @Test
//    void parsesVariationFalse_whenStatusIsNot200or204_andDtoVariationIsFalse() {
//        when(client.getByKey(eq(properties), eq("decider")))
//                .thenReturn(ResponseEntity.status(500)
//                        .body(new FlagDto(200, "decider", "BOOLEAN", "false")));
//
//        assertFalse(service.isEnabled("decider"));
//
//        verify(client).getByKey(eq(properties), eq("decider"));
//        verifyNoMoreInteractions(client);
//    }
//
//    @Test
//    void returnsFalse_whenStatusIsNot200or204_andDtoVariationIsNull() {
//        when(client.getByKey(eq(properties), eq("decider")))
//                .thenReturn(ResponseEntity.status(500)
//                        .body(new FlagDto(200, "decider", "BOOLEAN", null)));
//
//        assertThrows(IllegalStateException.class, () -> service.isEnabled("decider"));
//
//        verify(client).getByKey(eq(properties), eq("decider"));
//        verifyNoMoreInteractions(client);
//    }
//
//    @Test
//    void throws_whenStatusIsNot200or204_andBodyIsNull() {
//        when(client.getByKey(eq(properties), eq("decider")))
//                .thenReturn(ResponseEntity.status(500).body(null));
//
//        assertThrows(IllegalStateException.class, () -> service.isEnabled("decider"));
//
//        verify(client).getByKey(eq(properties), eq("decider"));
//        verifyNoMoreInteractions(client);
//    }
//}
