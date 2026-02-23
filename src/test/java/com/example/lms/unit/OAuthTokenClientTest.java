package com.example.lms.unit;

import com.example.lms.btp.destination.OAuthTokenClient;
import com.example.lms.btp.destination.dto.OAuthTokenDto;
import com.example.lms.btp.util.AuthUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OAuthTokenClientTest {

    private RestClient restClient;
    private OAuthTokenClient client;

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class, RETURNS_DEEP_STUBS);
        client = new OAuthTokenClient(restClient);
    }

    @Test
    void getToken_whenResponseIsNull_throws() {
        when(restClient.post()
                .uri(anyString())
                .contentType(any())
                .header(anyString(), anyString())
                .body(any(MultiValueMap.class))
                .retrieve()
                .body(eq(OAuthTokenDto.class)))
                .thenReturn(null);

        assertThatThrownBy(() ->
                client.getToken("https://xsuaa.example", "cid", "csecret")
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("no access_token");
    }

    @Test
    void getToken_whenAccessTokenIsNull_throws() {
        OAuthTokenDto dto = mock(OAuthTokenDto.class);
        when(dto.accessToken()).thenReturn(null);

        when(restClient.post()
                .uri(anyString())
                .contentType(any())
                .header(anyString(), anyString())
                .body(any(MultiValueMap.class))
                .retrieve()
                .body(eq(OAuthTokenDto.class)))
                .thenReturn(dto);

        assertThatThrownBy(() ->
                client.getToken("https://xsuaa.example", "cid", "csecret")
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("no access_token");
    }

    @Test
    void getToken_whenAccessTokenIsBlank_throws() {
        OAuthTokenDto dto = mock(OAuthTokenDto.class);
        when(dto.accessToken()).thenReturn("   ");

        when(restClient.post()
                .uri(anyString())
                .contentType(any())
                .header(anyString(), anyString())
                .body(any(MultiValueMap.class))
                .retrieve()
                .body(eq(OAuthTokenDto.class)))
                .thenReturn(dto);

        assertThatThrownBy(() ->
                client.getToken("https://xsuaa.example", "cid", "csecret")
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("no access_token");
    }
}