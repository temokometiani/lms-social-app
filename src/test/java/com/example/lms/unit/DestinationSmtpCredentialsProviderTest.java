package com.example.lms.unit;

import com.example.lms.smtp.SmtpCredentials;
import com.example.lms.smtp.destination.*;
import com.example.lms.smtp.dto.response.DestinationResponse;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DestinationSmtpCredentialsProviderTest {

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

        var provider = new DestinationSmtpCredentialsProvider(reader, tokenClient, destClient, "MY_DEST");

        SmtpCredentials creds = provider.get();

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

        var provider = new DestinationSmtpCredentialsProvider(reader, tokenClient, destClient, "MY_DEST");

        assertThrows(IllegalStateException.class, provider::get);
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
        // missing mail.host
        props.put("mail.port", "587");
        props.put("mail.username", "u1");
        props.put("mail.password", "p1");
        props.put("mail.from", "noreply@example.com");

        DestinationResponse resp = mock(DestinationResponse.class);
        when(resp.smtpProps()).thenReturn(props);

        when(destClient.getDestination(anyString(), anyString(), eq("MY_DEST")))
                .thenReturn(resp);

        var provider = new DestinationSmtpCredentialsProvider(reader, tokenClient, destClient, "MY_DEST");

        var ex = assertThrows(IllegalStateException.class, provider::get);
        assertTrue(ex.getMessage().contains("missing additionalProperties key: mail.host"));
    }
}
