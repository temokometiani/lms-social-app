package com.example.lms.unit;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.destination.*;
import com.example.lms.btp.smtp.destination.dto.DestinationDto;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DestinationSmtpApiClientTest {

    private static final String DEST_NAME = "MY_DEST";
    private static final String DEST_URI = "https://destination.example";
    private static final String TOKEN_URI = "https://token.example";

    @Test
    void returnsSmtpCredentials_whenDestinationHasProps() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getToken(TOKEN_URI, "clientId", "clientSecret"))
                .thenReturn("TOKEN");

        DestinationDto resp = mock(DestinationDto.class);
        when(resp.smtpProps()).thenReturn(new SmtpDestinationProperties(
                "smtp.example.com",
                587,
                "u1",
                "p1",
                "noreply@example.com"
        ));

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);
        ReflectionTestUtils.setField(client, "destinationName", DEST_NAME);

        SmtpCredentials creds = client.fetchFromDestination();

        assertAll(
                () -> assertEquals("smtp.example.com", creds.host()),
                () -> assertEquals(587, creds.port()),
                () -> assertEquals("u1", creds.username()),
                () -> assertEquals("p1", creds.password()),
                () -> assertEquals("noreply@example.com", creds.from())
        );

        verify(tokenClient).getToken(TOKEN_URI, "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI, "TOKEN", DEST_NAME);
        verify(resp).smtpProps();
        verifyNoMoreInteractions(tokenClient, destClient, resp);
    }

    @Test
    void throws_whenDestinationNull() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getToken(TOKEN_URI, "clientId", "clientSecret"))
                .thenReturn("TOKEN");

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME))
                .thenReturn(null);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);
        ReflectionTestUtils.setField(client, "destinationName", DEST_NAME);

        IllegalStateException ex = assertThrows(IllegalStateException.class, client::fetchFromDestination);
        assertTrue(ex.getMessage().contains("returned null"));

        verify(tokenClient).getToken(TOKEN_URI, "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI, "TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
    }

    @Test
    void throws_whenMissingRequiredProp() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getToken(TOKEN_URI, "clientId", "clientSecret"))
                .thenReturn("TOKEN");

        DestinationDto resp = mock(DestinationDto.class);
        when(resp.smtpProps()).thenReturn(new SmtpDestinationProperties(
                null, // missing host
                587,
                "u1",
                "p1",
                "noreply@example.com"
        ));

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME))
                .thenReturn(resp);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);
        ReflectionTestUtils.setField(client, "destinationName", DEST_NAME);

        IllegalStateException ex = assertThrows(IllegalStateException.class, client::fetchFromDestination);
        assertTrue(ex.getMessage().contains("mail.host"));

        verify(tokenClient).getToken(TOKEN_URI, "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI, "TOKEN", DEST_NAME);
        verify(resp).smtpProps();
        verifyNoMoreInteractions(tokenClient, destClient, resp);
    }
}
