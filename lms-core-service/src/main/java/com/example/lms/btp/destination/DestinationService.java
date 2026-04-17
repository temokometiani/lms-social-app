//package com.example.lms.btp.destination;
//
//import com.example.lms.btp.smtp.SmtpCredentials;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.cache.annotation.Cacheable;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Service;
//
//@Service
//@Profile("cloud")
//@RequiredArgsConstructor
//public class DestinationService {
//
//    private final DestinationSmtpApiClient destinationSmtpApiClient;
//
//    @Value("${app.smtp.destination-name}")
//    private String destinationName;
//
//    @Cacheable(
//            cacheNames = "smtpDestination",
//            key = "T(com.example.lms.tenant.context.TenantContext).getTenantId()"
//    )
//    public SmtpCredentials fetchCredentials() {
//        try {
//            return destinationSmtpApiClient.getSubscriberDestinationByName(destinationName);
//        } catch (DestinationNotFoundException ex) {
//            return destinationSmtpApiClient.getProviderDestinationByName(destinationName);
//        }
//    }
//}