//package com.example.lms.unit;
//
//import com.example.lms.btp.featureflags.FeatureFlagsService;
//import com.example.lms.btp.smtp.FeatureFlagBasedSmtpCredentialsProvider;
//import com.example.lms.btp.smtp.SmtpCredentials;
//import com.example.lms.btp.destination.DestinationService;
//import org.junit.jupiter.api.Test;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class FeatureFlagBasedSmtpCredentialsProviderTest {
//
//    @Test
//    void usesDestinationService_whenFlagTrue() {
//        FeatureFlagsService flags = mock(FeatureFlagsService.class);
//        DestinationService destinationService = mock(DestinationService.class);
//
//        SmtpCredentials fallback = new SmtpCredentials("fallback", 25, "u", "p", "from");
//        SmtpCredentials expected = new SmtpCredentials("dest", 587, "du", "dp", "dfrom");
//
//        when(flags.isEnabled("decider")).thenReturn(true);
//        when(destinationService.fetchCredentials()).thenReturn(expected);
//
//        var provider = new FeatureFlagBasedSmtpCredentialsProvider(flags, destinationService, fallback);
//        ReflectionTestUtils.setField(provider, "flagKey", "decider");
//
//        var result = provider.get();
//
//        assertSame(expected, result);
//        verify(destinationService).fetchCredentials();
//        verifyNoMoreInteractions(destinationService);
//    }
//
//    @Test
//    void returnsFallbackCredentials_whenFlagFalse() {
//        FeatureFlagsService flags = mock(FeatureFlagsService.class);
//        DestinationService destinationService = mock(DestinationService.class);
//
//        SmtpCredentials fallback = new SmtpCredentials("fallback", 25, "u", "p", "from");
//        when(flags.isEnabled("decider")).thenReturn(false);
//
//        var provider = new FeatureFlagBasedSmtpCredentialsProvider(flags, destinationService, fallback);
//        ReflectionTestUtils.setField(provider, "flagKey", "decider");
//
//        var result = provider.get();
//
//        assertSame(fallback, result);
//        verifyNoInteractions(destinationService);
//    }
//
//    @Test
//    void whenFlagKeyNotSet_usesFallback() {
//        FeatureFlagsService flags = mock(FeatureFlagsService.class);
//        DestinationService destinationService = mock(DestinationService.class);
//
//        SmtpCredentials fallback = new SmtpCredentials("fallback", 25, "u", "p", "from");
//
//        var provider = new FeatureFlagBasedSmtpCredentialsProvider(flags, destinationService, fallback);
//
//
//        var result = provider.get();
//
//        assertSame(fallback, result);
//        verifyNoInteractions(destinationService);
//    }
//
//    @Test
//    void whenFlagServiceThrows_propagatesException() {
//        FeatureFlagsService flags = mock(FeatureFlagsService.class);
//        DestinationService destinationService = mock(DestinationService.class);
//
//        SmtpCredentials fallback = new SmtpCredentials("fallback", 25, "u", "p", "from");
//
//        when(flags.isEnabled("decider")).thenThrow(new RuntimeException("flag error"));
//
//        var provider = new FeatureFlagBasedSmtpCredentialsProvider(flags, destinationService, fallback);
//        ReflectionTestUtils.setField(provider, "flagKey", "decider");
//
//        assertThrows(RuntimeException.class, provider::get);
//    }
//}
