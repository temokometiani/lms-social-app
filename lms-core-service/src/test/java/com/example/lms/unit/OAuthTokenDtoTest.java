//package com.example.lms.unit;
//
//import com.example.lms.btp.destination.dto.OAuthTokenDto;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.Test;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//class OAuthTokenDtoTest {
//
//    @Test
//    void record_constructor_setsFieldsCorrectly() {
//        OAuthTokenDto dto =
//                new OAuthTokenDto("T", "Bearer", 100L);
//
//        assertThat(dto.accessToken()).isEqualTo("T");
//        assertThat(dto.tokenType()).isEqualTo("Bearer");
//        assertThat(dto.expiresIn()).isEqualTo(100L);
//    }
//}