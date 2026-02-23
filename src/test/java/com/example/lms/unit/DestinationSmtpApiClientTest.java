package com.example.lms.unit;

import com.example.lms.btp.destination.*;
import com.example.lms.btp.destination.dto.DestinationConfigurationDto;
import com.example.lms.btp.destination.dto.DestinationDto;
import com.example.lms.btp.smtp.SmtpCredentials;
import org.junit.jupiter.api.Test;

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

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword("p1");
        cfg.setFrom("noreply@example.com");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);

        SmtpCredentials creds = client.getByName(DEST_NAME);

        assertAll(
                () -> assertEquals("smtp.example.com", creds.host()),
                () -> assertEquals(587, creds.port()),
                () -> assertEquals("u1", creds.username()),
                () -> assertEquals("p1", creds.password()),
                () -> assertEquals("noreply@example.com", creds.from())
        );

        verify(tokenClient).getToken(TOKEN_URI, "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI, "TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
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

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> client.getByName(DEST_NAME));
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

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost(null);
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword("p1");
        cfg.setFrom("noreply@example.com");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME))
                .thenReturn(resp);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> client.getByName(DEST_NAME));
        assertTrue(ex.getMessage().contains("mail.host"));

        verify(tokenClient).getToken(TOKEN_URI, "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI, "TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
    }

    @Test
    void throws_whenUsernameMissing() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getToken(TOKEN_URI, "id", "secret"))
                .thenReturn("TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername(null);
        cfg.setPassword("p1");
        cfg.setFrom("from@test");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME))
                .thenReturn(resp);

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        IllegalStateException ex =
                assertThrows(IllegalStateException.class, () -> client.getByName(DEST_NAME));

        assertTrue(ex.getMessage().contains("mail.username"));
    }

    @Test
    void throws_whenPasswordMissing() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getToken(TOKEN_URI, "id", "secret"))
                .thenReturn("TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword(null);
        cfg.setFrom("from@test");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME))
                .thenReturn(resp);

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        assertThrows(IllegalStateException.class, () -> client.getByName(DEST_NAME));
    }

    @Test
    void throws_whenFromMissing() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getToken(TOKEN_URI, "id", "secret"))
                .thenReturn("TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword("p1");
        cfg.setFrom(null);

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "TOKEN", DEST_NAME))
                .thenReturn(resp);

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        assertThrows(IllegalStateException.class, () -> client.getByName(DEST_NAME));
    }

    @Test
    void throws_whenTokenClientFails() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getToken(any(), any(), any()))
                .thenThrow(new RuntimeException("token failed"));

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        assertThrows(RuntimeException.class, () -> client.getByName(DEST_NAME));

        verifyNoInteractions(destClient);
    }
}
