//package com.example.lms.unit;
//
//import com.example.lms.btp.destination.DestinationNotFoundException;
//import com.example.lms.btp.destination.DestinationService;
//import com.example.lms.btp.destination.DestinationSmtpApiClient;
//import com.example.lms.btp.smtp.SmtpCredentials;
//import org.junit.jupiter.api.Test;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import static org.junit.jupiter.api.Assertions.assertSame;
//import static org.mockito.Mockito.*;
//
//class DestinationServiceTest {
//
//    private static final String DEST_NAME = "SMTP_SERVER_DEST";
//
//    @Test
//    void returnsSubscriberDestination_whenSubscriberDestinationExists() {
//        DestinationSmtpApiClient apiClient = mock(DestinationSmtpApiClient.class);
//        DestinationService service = new DestinationService(apiClient);
//
//        ReflectionTestUtils.setField(service, "destinationName", DEST_NAME);
//
//        SmtpCredentials expected = new SmtpCredentials(
//                "smtp.subscriber.example",
//                587,
//                "user",
//                "pass",
//                "from@example.com"
//        );
//
//        when(apiClient.getSubscriberDestinationByName(DEST_NAME)).thenReturn(expected);
//
//        SmtpCredentials actual = service.fetchCredentials();
//
//        assertSame(expected, actual);
//
//        verify(apiClient).getSubscriberDestinationByName(DEST_NAME);
//        verifyNoMoreInteractions(apiClient);
//    }
//
//    @Test
//    void fallsBackToProviderDestination_whenSubscriberDestinationNotFound() {
//        DestinationSmtpApiClient apiClient = mock(DestinationSmtpApiClient.class);
//        DestinationService service = new DestinationService(apiClient);
//
//        ReflectionTestUtils.setField(service, "destinationName", DEST_NAME);
//
//        SmtpCredentials expected = new SmtpCredentials(
//                "smtp.provider.example",
//                587,
//                "user",
//                "pass",
//                "from@example.com"
//        );
//
//        when(apiClient.getSubscriberDestinationByName(DEST_NAME))
//                .thenThrow(new com.example.lms.btp.destination.DestinationNotFoundException("not found"));
//
//        when(apiClient.getProviderDestinationByName(DEST_NAME)).thenReturn(expected);
//
//        SmtpCredentials actual = service.fetchCredentials();
//
//        assertSame(expected, actual);
//
//        verify(apiClient).getSubscriberDestinationByName(DEST_NAME);
//        verify(apiClient).getProviderDestinationByName(DEST_NAME);
//        verifyNoMoreInteractions(apiClient);
//    }
//}