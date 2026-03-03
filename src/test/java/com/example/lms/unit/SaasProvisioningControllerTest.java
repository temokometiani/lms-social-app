package com.example.lms.unit;

import com.example.lms.saas.controller.SaasProvisioningController;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import com.example.lms.saas.service.SaasProvisioningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SaasProvisioningController.class)
@Import(SaasProvisioningControllerTest.MethodSecurityTestConfig.class)
class SaasProvisioningControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    SaasProvisioningService service;

    @EnableMethodSecurity
    static class MethodSecurityTestConfig {
    }

    @Test
    void subscribe_returns403_withoutCallbackScope() throws Exception {
        mockMvc.perform(put("/callback/v1.0/tenants/{tenantId}", "t1")
                        .contentType("application/json")
                        .content("{\"subscribedSubdomain\":\"tenant-a\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unsubscribe_returns403_withoutCallbackScope() throws Exception {
        mockMvc.perform(delete("/callback/v1.0/tenants/{tenantId}", "t1"))
                .andExpect(status().isForbidden());
    }
}