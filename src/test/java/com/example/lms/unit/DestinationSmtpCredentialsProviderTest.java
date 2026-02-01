package com.example.lms.unit;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.destination.DestinationSmtpApiClient;
import com.example.lms.btp.smtp.destination.DestinationSmtpCredentialsProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class DestinationSmtpCredentialsProviderTest {

    @Test
    void delegatesToApiClient() {
        var api = mock(DestinationSmtpApiClient.class);
        var expected = new SmtpCredentials("h", 25, "u", "p", "f");

        when(api.fetchCreds()).thenReturn(expected);

        var provider = new DestinationSmtpCredentialsProvider(api);

        SmtpCredentials actual = provider.get();

        assertSame(expected, actual);
        verify(api, times(1)).fetchCreds();
    }
}
