package com.example.lms.unit;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.destination.*;
import com.example.lms.btp.smtp.dto.response.DestinationResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DestinationSmtpApiClientTest {

    private static final String DEST_NAME = "MY_DEST";
    private static final URI DEST_URI = URI.create("https://destination.example");
    private static final URI TOKEN_URI = URI.create("https://token.example");

    @Test
    void returnsSmtpCredentials_whenDestinationHasProps() {
        // arrange
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);
        ObjectMapper objectMapper = new ObjectMapper();

        DestinationServiceProperties binding = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getClientCredentialsToken(TOKEN_URI.toString(), "clientId", "clientSecret"))
                .thenReturn("TOKEN");

        DestinationResponse resp = mock(DestinationResponse.class);
        when(resp.smtpProps(any(ObjectMapper.class)))
                .thenReturn(new SmtpDestinationProperties(
                        "smtp.example.com",
                        587,
                        "u1",
                        "p1",
                        "noreply@example.com"
                ));

        when(destClient.getDestination(DEST_URI.toString(), "TOKEN", DEST_NAME))
                .thenReturn(resp);

        DestinationSmtpApiClient api =
                new DestinationSmtpApiClient(binding, tokenClient, destClient, objectMapper, DEST_NAME);

        // act
        SmtpCredentials creds = api.fetchCreds();

        // assert
        assertAll(
                () -> assertEquals("smtp.example.com", creds.host()),
                () -> assertEquals(587, creds.port()),
                () -> assertEquals("u1", creds.username()),
                () -> assertEquals("p1", creds.password()),
                () -> assertEquals("noreply@example.com", creds.from())
        );

        verify(tokenClient).getClientCredentialsToken(TOKEN_URI.toString(), "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI.toString(), "TOKEN", DEST_NAME);
        verify(resp).smtpProps(same(objectMapper));
        verifyNoMoreInteractions(tokenClient, destClient, resp);
    }

    @Test
    void throws_whenDestinationNull() {
        // arrange
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);
        ObjectMapper objectMapper = new ObjectMapper();

        DestinationServiceProperties binding = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getClientCredentialsToken(TOKEN_URI.toString(), "clientId", "clientSecret"))
                .thenReturn("TOKEN");

        when(destClient.getDestination(DEST_URI.toString(), "TOKEN", DEST_NAME))
                .thenReturn(null);

        DestinationSmtpApiClient api =
                new DestinationSmtpApiClient(binding, tokenClient, destClient, objectMapper, DEST_NAME);

        // act + assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, api::fetchCreds);
        assertTrue(ex.getMessage().contains("returned null"));

        verify(tokenClient).getClientCredentialsToken(TOKEN_URI.toString(), "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI.toString(), "TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
    }

    @Test
    void throws_whenMissingRequiredProp() {
        // arrange
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);
        ObjectMapper objectMapper = new ObjectMapper();

        DestinationServiceProperties binding = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getClientCredentialsToken(TOKEN_URI.toString(), "clientId", "clientSecret"))
                .thenReturn("TOKEN");

        DestinationResponse resp = mock(DestinationResponse.class);
        when(resp.smtpProps(any(ObjectMapper.class)))
                .thenReturn(new SmtpDestinationProperties(
                        null, // missing host
                        587,
                        "u1",
                        "p1",
                        "noreply@example.com"
                ));

        when(destClient.getDestination(DEST_URI.toString(), "TOKEN", DEST_NAME))
                .thenReturn(resp);

        DestinationSmtpApiClient api =
                new DestinationSmtpApiClient(binding, tokenClient, destClient, objectMapper, DEST_NAME);

        IllegalStateException ex = assertThrows(IllegalStateException.class, api::fetchCreds);
        assertTrue(ex.getMessage().contains("mail.host"));

        verify(tokenClient).getClientCredentialsToken(TOKEN_URI.toString(), "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI.toString(), "TOKEN", DEST_NAME);
        verify(resp).smtpProps(same(objectMapper));
        verifyNoMoreInteractions(tokenClient, destClient, resp);
    }
}
