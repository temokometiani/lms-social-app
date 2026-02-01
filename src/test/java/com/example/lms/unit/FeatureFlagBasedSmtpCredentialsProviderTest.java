package com.example.lms.unit;

import com.example.lms.btp.featureflags.FeatureFlagsService;
import com.example.lms.btp.smtp.FeatureFlagBasedSmtpCredentialsProvider;
import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.SmtpCredentialsProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FeatureFlagBasedSmtpCredentialsProviderTest {

    @Test
    void usesDestinationProvider_whenFlagTrue() {
        FeatureFlagsService flags = mock(FeatureFlagsService.class);
        SmtpCredentialsProvider destination = mock(SmtpCredentialsProvider.class);
        SmtpCredentialsProvider ups = mock(SmtpCredentialsProvider.class);

        when(flags.isEnabled("decider")).thenReturn(true);

        SmtpCredentials expected = new SmtpCredentials("h", 25, "u", "p", "from");
        when(destination.get()).thenReturn(expected);

        var provider = new FeatureFlagBasedSmtpCredentialsProvider(flags, "decider", destination, ups);

        var result = provider.get();

        assertSame(expected, result);
        verify(destination, times(1)).get();
        verify(ups, never()).get();
    }

    @Test
    void usesUpsProvider_whenFlagFalse() {
        FeatureFlagsService flags = mock(FeatureFlagsService.class);
        SmtpCredentialsProvider destination = mock(SmtpCredentialsProvider.class);
        SmtpCredentialsProvider ups = mock(SmtpCredentialsProvider.class);

        when(flags.isEnabled("decider")).thenReturn(false);

        SmtpCredentials expected = new SmtpCredentials("h2", 25, "u2", "p2", "from2");
        when(ups.get()).thenReturn(expected);

        var provider = new FeatureFlagBasedSmtpCredentialsProvider(flags, "decider", destination, ups);

        var result = provider.get();

        assertSame(expected, result);
        verify(ups, times(1)).get();
        verify(destination, never()).get();
    }
}
