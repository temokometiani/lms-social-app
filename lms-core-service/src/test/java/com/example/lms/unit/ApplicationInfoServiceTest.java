package com.example.lms.unit;

import com.example.lms.applicationinfo.dto.ApplicationInfoResponse;
import com.example.lms.applicationinfo.model.XsuaaCredentials;
import com.example.lms.applicationinfo.service.ApplicationInfoService;
import com.example.lms.applicationinfo.service.XsuaaBindingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ApplicationInfoServiceTest {

    @Test
    void shouldBuildTokenUrlAndReturnClientData() {
        XsuaaBindingService binding = Mockito.mock(XsuaaBindingService.class);
        when(binding.readCredentials()).thenReturn(
                new XsuaaCredentials("https://uaa.example.com", "cid", "csecret")
        );

        ApplicationInfoService service = new ApplicationInfoService(binding);

        ApplicationInfoResponse response = service.getApplicationInfo();

        assertThat(response.tokenUrl()).isEqualTo("https://uaa.example.com/oauth/token");
        assertThat(response.clientId()).isEqualTo("cid");
        assertThat(response.clientSecret()).isEqualTo("csecret");
    }
}