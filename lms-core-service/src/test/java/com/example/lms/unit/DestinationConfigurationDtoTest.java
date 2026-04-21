//package com.example.lms.unit;
//
//import com.example.lms.btp.destination.dto.DestinationConfigurationDto;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.Test;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//class DestinationConfigurationDtoTest {
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Test
//    void deserializes_fromJson_withCustomPropertyNames() throws Exception {
//
//        String json = """
//            {
//              "Name": "SMTP_DEST",
//              "Type": "MAIL",
//              "mail.host": "smtp.example.com",
//              "mail.port": 587,
//              "mail.username": "user1",
//              "mail.password": "secret",
//              "mail.from": "noreply@example.com",
//              "unknownField": "ignored"
//            }
//            """;
//
//        DestinationConfigurationDto dto =
//                objectMapper.readValue(json, DestinationConfigurationDto.class);
//
//        assertThat(dto.getName()).isEqualTo("SMTP_DEST");
//        assertThat(dto.getType()).isEqualTo("MAIL");
//        assertThat(dto.getHost()).isEqualTo("smtp.example.com");
//        assertThat(dto.getPort()).isEqualTo(587);
//        assertThat(dto.getUsername()).isEqualTo("user1");
//        assertThat(dto.getPassword()).isEqualTo("secret");
//        assertThat(dto.getFrom()).isEqualTo("noreply@example.com");
//    }
//
//    @Test
//    void setters_andGetters_workCorrectly() {
//        DestinationConfigurationDto dto = new DestinationConfigurationDto();
//
//        dto.setName("N");
//        dto.setType("T");
//        dto.setHost("H");
//        dto.setPort(25);
//        dto.setUsername("U");
//        dto.setPassword("P");
//        dto.setFrom("F");
//
//        assertThat(dto.getName()).isEqualTo("N");
//        assertThat(dto.getType()).isEqualTo("T");
//        assertThat(dto.getHost()).isEqualTo("H");
//        assertThat(dto.getPort()).isEqualTo(25);
//        assertThat(dto.getUsername()).isEqualTo("U");
//        assertThat(dto.getPassword()).isEqualTo("P");
//        assertThat(dto.getFrom()).isEqualTo("F");
//    }
//}