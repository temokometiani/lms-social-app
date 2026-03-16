package com.example.lms.unit;

import com.example.lms.btp.destination.DestinationServiceClient;
import com.example.lms.btp.destination.DestinationServiceProperties;
import com.example.lms.btp.destination.DestinationSmtpApiClient;
import com.example.lms.btp.destination.OAuthTokenClient;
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
    void returnsSmtpCredentials_whenSubscriberDestinationHasProps() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getSubscriberToken()).thenReturn("SUBSCRIBER_TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword("p1");
        cfg.setFrom("noreply@example.com");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);

        SmtpCredentials creds = client.getSubscriberDestinationByName(DEST_NAME);

        assertAll(
                () -> assertEquals("smtp.example.com", creds.host()),
                () -> assertEquals(587, creds.port()),
                () -> assertEquals("u1", creds.username()),
                () -> assertEquals("p1", creds.password()),
                () -> assertEquals("noreply@example.com", creds.from())
        );

        verify(tokenClient).getSubscriberToken();
        verify(destClient).getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
    }

    @Test
    void returnsSmtpCredentials_whenProviderDestinationHasProps() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getProviderToken(TOKEN_URI, "clientId", "clientSecret"))
                .thenReturn("PROVIDER_TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword("p1");
        cfg.setFrom("noreply@example.com");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "PROVIDER_TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);

        SmtpCredentials creds = client.getProviderDestinationByName(DEST_NAME);

        assertAll(
                () -> assertEquals("smtp.example.com", creds.host()),
                () -> assertEquals(587, creds.port()),
                () -> assertEquals("u1", creds.username()),
                () -> assertEquals("p1", creds.password()),
                () -> assertEquals("noreply@example.com", creds.from())
        );

        verify(tokenClient).getProviderToken(TOKEN_URI, "clientId", "clientSecret");
        verify(destClient).getDestination(DEST_URI, "PROVIDER_TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
    }

    @Test
    void throws_whenDestinationNull_forSubscriber() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getSubscriberToken()).thenReturn("SUBSCRIBER_TOKEN");
        when(destClient.getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME)).thenReturn(null);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> client.getSubscriberDestinationByName(DEST_NAME)
        );

        assertTrue(ex.getMessage().contains("returned null"));

        verify(tokenClient).getSubscriberToken();
        verify(destClient).getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
    }

    @Test
    void throws_whenMissingRequiredProp_forSubscriber() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props = new DestinationServiceProperties(
                "clientId",
                "clientSecret",
                DEST_URI,
                TOKEN_URI
        );

        when(tokenClient.getSubscriberToken()).thenReturn("SUBSCRIBER_TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost(null);
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword("p1");
        cfg.setFrom("noreply@example.com");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client = new DestinationSmtpApiClient(props, tokenClient, destClient);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> client.getSubscriberDestinationByName(DEST_NAME)
        );

        assertTrue(ex.getMessage().contains("mail.host"));

        verify(tokenClient).getSubscriberToken();
        verify(destClient).getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME);
        verifyNoMoreInteractions(tokenClient, destClient);
    }

    @Test
    void throws_whenUsernameMissing_forSubscriber() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getSubscriberToken()).thenReturn("SUBSCRIBER_TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername(null);
        cfg.setPassword("p1");
        cfg.setFrom("from@test");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> client.getSubscriberDestinationByName(DEST_NAME)
        );

        assertTrue(ex.getMessage().contains("mail.username"));
    }

    @Test
    void throws_whenPasswordMissing_forSubscriber() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getSubscriberToken()).thenReturn("SUBSCRIBER_TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword(null);
        cfg.setFrom("from@test");

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        assertThrows(
                IllegalStateException.class,
                () -> client.getSubscriberDestinationByName(DEST_NAME)
        );
    }

    @Test
    void throws_whenFromMissing_forSubscriber() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getSubscriberToken()).thenReturn("SUBSCRIBER_TOKEN");

        DestinationConfigurationDto cfg = new DestinationConfigurationDto();
        cfg.setHost("smtp.example.com");
        cfg.setPort(587);
        cfg.setUsername("u1");
        cfg.setPassword("p1");
        cfg.setFrom(null);

        DestinationDto resp = new DestinationDto();
        resp.setDestinationConfiguration(cfg);

        when(destClient.getDestination(DEST_URI, "SUBSCRIBER_TOKEN", DEST_NAME)).thenReturn(resp);

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        assertThrows(
                IllegalStateException.class,
                () -> client.getSubscriberDestinationByName(DEST_NAME)
        );
    }

    @Test
    void throws_whenSubscriberTokenClientFails() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getSubscriberToken())
                .thenThrow(new RuntimeException("token failed"));

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        assertThrows(
                RuntimeException.class,
                () -> client.getSubscriberDestinationByName(DEST_NAME)
        );

        verifyNoInteractions(destClient);
    }

    @Test
    void throws_whenProviderTokenClientFails() {
        OAuthTokenClient tokenClient = mock(OAuthTokenClient.class);
        DestinationServiceClient destClient = mock(DestinationServiceClient.class);

        DestinationServiceProperties props =
                new DestinationServiceProperties("id", "secret", DEST_URI, TOKEN_URI);

        when(tokenClient.getProviderToken(any(), any(), any()))
                .thenThrow(new RuntimeException("token failed"));

        DestinationSmtpApiClient client =
                new DestinationSmtpApiClient(props, tokenClient, destClient);

        assertThrows(
                RuntimeException.class,
                () -> client.getProviderDestinationByName(DEST_NAME)
        );

        verifyNoInteractions(destClient);
    }
}