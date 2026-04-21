//package com.example.lms.unit;
//
//import com.example.lms.btp.destination.CurrentJwtTokenService;
//import com.example.lms.btp.destination.OAuthTokenClient;
//import com.example.lms.btp.destination.dto.OAuthTokenDto;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.client.RestClient;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.Assertions.assertThatThrownBy;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
//class OAuthTokenClientTest {
//
//    private RestClient restClient;
//    private CurrentJwtTokenService currentJwtTokenService;
//    private OAuthTokenClient client;
//
//    @BeforeEach
//    void setUp() {
//        restClient = mock(RestClient.class, RETURNS_DEEP_STUBS);
//        currentJwtTokenService = mock(CurrentJwtTokenService.class);
//        client = new OAuthTokenClient(restClient, currentJwtTokenService);
//    }
//
//    @Test
//    void getProviderToken_whenResponseIsNull_throws() {
//        when(restClient.post()
//                .uri(anyString())
//                .contentType(any())
//                .header(anyString(), anyString())
//                .body(any(MultiValueMap.class))
//                .retrieve()
//                .body(eq(OAuthTokenDto.class)))
//                .thenReturn(null);
//
//        assertThatThrownBy(() ->
//                client.getProviderToken("https://xsuaa.example", "cid", "csecret")
//        )
//                .isInstanceOf(IllegalStateException.class)
//                .hasMessageContaining("null");
//    }
//
//    @Test
//    void getProviderToken_whenAccessTokenIsNull_throws() {
//        OAuthTokenDto dto = mock(OAuthTokenDto.class);
//        when(dto.accessToken()).thenReturn(null);
//
//        when(restClient.post()
//                .uri(anyString())
//                .contentType(any())
//                .header(anyString(), anyString())
//                .body(any(MultiValueMap.class))
//                .retrieve()
//                .body(eq(OAuthTokenDto.class)))
//                .thenReturn(dto);
//
//        assertThatThrownBy(() ->
//                client.getProviderToken("https://xsuaa.example", "cid", "csecret")
//        )
//                .isInstanceOf(IllegalStateException.class)
//                .hasMessageContaining("access_token");
//    }
//
//    @Test
//    void getProviderToken_whenAccessTokenIsBlank_throws() {
//        OAuthTokenDto dto = mock(OAuthTokenDto.class);
//        when(dto.accessToken()).thenReturn("   ");
//
//        when(restClient.post()
//                .uri(anyString())
//                .contentType(any())
//                .header(anyString(), anyString())
//                .body(any(MultiValueMap.class))
//                .retrieve()
//                .body(eq(OAuthTokenDto.class)))
//                .thenReturn(dto);
//
//        assertThatThrownBy(() ->
//                client.getProviderToken("https://xsuaa.example", "cid", "csecret")
//        )
//                .isInstanceOf(IllegalStateException.class)
//                .hasMessageContaining("access_token");
//    }
//
//    @Test
//    void getProviderToken_whenResponseValid_returnsAccessToken() {
//        OAuthTokenDto dto = mock(OAuthTokenDto.class);
//        when(dto.accessToken()).thenReturn("provider-token");
//
//        when(restClient.post()
//                .uri(anyString())
//                .contentType(any())
//                .header(anyString(), anyString())
//                .body(any(MultiValueMap.class))
//                .retrieve()
//                .body(eq(OAuthTokenDto.class)))
//                .thenReturn(dto);
//
//        String token = client.getProviderToken("https://xsuaa.example", "cid", "csecret");
//
//        assertThat(token).isEqualTo("provider-token");
//    }
//
//    @Test
//    void getSubscriberToken_returnsCurrentJwtTokenValue() {
//        when(currentJwtTokenService.getRequiredTokenValue()).thenReturn("subscriber-token");
//
//        String token = client.getSubscriberToken();
//
//        assertThat(token).isEqualTo("subscriber-token");
//        verify(currentJwtTokenService).getRequiredTokenValue();
//        verifyNoMoreInteractions(currentJwtTokenService);
//    }
//}