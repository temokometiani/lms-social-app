package com.example.lms.unit;

import com.example.lms.btp.destination.DestinationService;
import com.example.lms.btp.destination.DestinationSmtpApiClient;
import com.example.lms.btp.smtp.SmtpCredentials;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class DestinationServiceTest {

    private static final String DEST_NAME = "MY_DEST";

    @Test
    void delegatesToApiClient() {

        DestinationSmtpApiClient apiClient = mock(DestinationSmtpApiClient.class);
        SmtpCredentials expected = new SmtpCredentials("h", 25, "u", "p", "from");

        when(apiClient.getByName(DEST_NAME)).thenReturn(expected);

        DestinationService service = new DestinationService(apiClient);
        ReflectionTestUtils.setField(service, "destinationName", DEST_NAME);

        SmtpCredentials result = service.fetchCredentials();

        assertSame(expected, result);
        verify(apiClient, times(1)).getByName(DEST_NAME);
        verifyNoMoreInteractions(apiClient);
    }

    @Test
    void fetchCredentials_whenDestinationNameNull_stillDelegatesWithNull() {

        DestinationSmtpApiClient apiClient = mock(DestinationSmtpApiClient.class);
        SmtpCredentials expected = new SmtpCredentials("h", 25, "u", "p", "from");

        when(apiClient.getByName(null)).thenReturn(expected);

        DestinationService service = new DestinationService(apiClient);

        SmtpCredentials result = service.fetchCredentials();

        assertSame(expected, result);
        verify(apiClient).getByName(null);
        verifyNoMoreInteractions(apiClient);
    }
}
