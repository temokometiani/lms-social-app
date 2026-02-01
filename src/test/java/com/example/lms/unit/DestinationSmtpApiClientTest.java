package com.example.lms.unit;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.btp.smtp.destination.*;
import com.example.lms.btp.smtp.dto.response.DestinationResponse;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DestinationSmtpApiClientTest {

    @Test
    void returnsSmtpCredentials_whenDestinationHasProps() {
        var reader = mock(VcapServicesDestinationBindingReader.class);
        var tokenClient = mock(OAuthTokenClient.class);
        var destClient = mock(DestinationServiceClient.class);

        when(reader.read()).thenReturn(new DestinationBindingCredentials(
                "clientId",
                "clientSecret",
                URI.create("https://destination.example"),
                URI.create("https://token.example")
        ));
        when(tokenClient.getClientCredentialsToken(anyString(), anyString(), anyString()))
                .thenReturn("TOKEN");

        Map<String, Object> props = new HashMap<>();
        props.put("mail.host", "smtp.example.com");
        props.put("mail.port", "587");
        props.put("mail.username", "u1");
        props.put("mail.password", "p1");
        props.put("mail.from", "noreply@example.com");

        DestinationResponse resp = mock(DestinationResponse.class);
        when(resp.smtpProps()).thenReturn(props);

        when(destClient.getDestination(anyString(), anyString(), eq("MY_DEST")))
                .thenReturn(resp);

        var api = new DestinationSmtpApiClient(reader, tokenClient, destClient, "MY_DEST");

        SmtpCredentials creds = api.fetchCreds();

        assertEquals("smtp.example.com", creds.host());
        assertEquals(587, creds.port());
        assertEquals("u1", creds.username());
        assertEquals("p1", creds.password());
        assertEquals("noreply@example.com", creds.from());
    }

    @Test
    void throws_whenDestinationNull() {
        var reader = mock(VcapServicesDestinationBindingReader.class);
        var tokenClient = mock(OAuthTokenClient.class);
        var destClient = mock(DestinationServiceClient.class);

        when(reader.read()).thenReturn(new DestinationBindingCredentials(
                "clientId",
                "clientSecret",
                URI.create("https://destination.example"),
                URI.create("https://token.example")
        ));
        when(tokenClient.getClientCredentialsToken(anyString(), anyString(), anyString()))
                .thenReturn("TOKEN");
        when(destClient.getDestination(anyString(), anyString(), anyString()))
                .thenReturn(null);

        var api = new DestinationSmtpApiClient(reader, tokenClient, destClient, "MY_DEST");

        assertThrows(IllegalStateException.class, api::fetchCreds);
    }

    @Test
    void throws_whenMissingRequiredProp() {
        var reader = mock(VcapServicesDestinationBindingReader.class);
        var tokenClient = mock(OAuthTokenClient.class);
        var destClient = mock(DestinationServiceClient.class);

        when(reader.read()).thenReturn(new DestinationBindingCredentials(
                "clientId",
                "clientSecret",
                URI.create("https://destination.example"),
                URI.create("https://token.example")
        ));
        when(tokenClient.getClientCredentialsToken(anyString(), anyString(), anyString()))
                .thenReturn("TOKEN");

        Map<String, Object> props = new HashMap<>();
        props.put("mail.port", "587");
        props.put("mail.username", "u1");
        props.put("mail.password", "p1");
        props.put("mail.from", "noreply@example.com");

        DestinationResponse resp = mock(DestinationResponse.class);
        when(resp.smtpProps()).thenReturn(props);

        when(destClient.getDestination(anyString(), anyString(), eq("MY_DEST")))
                .thenReturn(resp);

        var api = new DestinationSmtpApiClient(reader, tokenClient, destClient, "MY_DEST");

        var ex = assertThrows(IllegalStateException.class, api::fetchCreds);
        assertTrue(ex.getMessage().contains("missing key: mail.host"));
    }
}
