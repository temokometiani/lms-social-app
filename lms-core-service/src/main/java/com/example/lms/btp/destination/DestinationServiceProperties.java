//package com.example.lms.btp.destination;
//
//
//import jakarta.validation.constraints.NotBlank;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.context.annotation.Profile;
//import org.springframework.validation.annotation.Validated;
//
//
//@Validated
//@Profile("cloud")
//@ConfigurationProperties(prefix = "btp.services.destination-service")
//public record DestinationServiceProperties(
//        @NotBlank
//        String clientId,
//
//        @NotBlank
//        String clientSecret,
//
//        @NotBlank
//        String uri,
//
//        @NotBlank
//        String tokenUrl,
//
//        @NotBlank
//        String xsappname
//) {}