package com.example.lms.unit;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.destination.DestinationService;
import com.example.lms.btp.smtp.destination.DestinationSmtpApiClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class DestinationServiceTest {

    @Test
    void delegatesToApiClient() {
        DestinationSmtpApiClient apiClient = mock(DestinationSmtpApiClient.class);
        SmtpCredentials expected = new SmtpCredentials("h", 25, "u", "p", "from");

        when(apiClient.fetchFromDestination()).thenReturn(expected);

        DestinationService service = new DestinationService(apiClient);

        SmtpCredentials result = service.fetchCredentials();

        assertSame(expected, result);
        verify(apiClient).fetchFromDestination();
        verifyNoMoreInteractions(apiClient);
    }
}
