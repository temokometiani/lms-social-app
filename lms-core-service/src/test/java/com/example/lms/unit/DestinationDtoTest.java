//package com.example.lms.unit;
//
//import com.example.lms.btp.destination.dto.DestinationConfigurationDto;
//import com.example.lms.btp.destination.dto.DestinationDto;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.Test;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//class DestinationDtoTest {
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Test
//    void deserializes_nestedDestinationConfiguration() throws Exception {
//
//        String json = """
//            {
//              "destinationConfiguration": {
//                "Name": "SMTP",
//                "mail.host": "smtp.example.com",
//                "mail.port": 587
//              }
//            }
//            """;
//
//        DestinationDto dto =
//                objectMapper.readValue(json, DestinationDto.class);
//
//        assertThat(dto.getDestinationConfiguration()).isNotNull();
//        assertThat(dto.getDestinationConfiguration().getName()).isEqualTo("SMTP");
//        assertThat(dto.getDestinationConfiguration().getHost()).isEqualTo("smtp.example.com");
//        assertThat(dto.getDestinationConfiguration().getPort()).isEqualTo(587);
//    }
//
//    @Test
//    void setter_andGetter_work() {
//        DestinationDto dto = new DestinationDto();
//
//        DestinationConfigurationDto config = new DestinationConfigurationDto();
//        config.setName("TEST");
//
//        dto.setDestinationConfiguration(config);
//
//        assertThat(dto.getDestinationConfiguration()).isSameAs(config);
//    }
//}