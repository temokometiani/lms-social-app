package com.example.lms.tenant.cloud.client;

import com.example.lms.tenant.cloud.config.properties.ServiceManagerProperties;
import com.example.lms.tenant.cloud.dto.ServiceManagerBindingResponse;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateBindingRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateInstanceRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerResourceResponse;
import com.example.lms.tenant.cloud.service.ServiceManagerTokenService;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class ServiceManagerClient {

    private final RestTemplate restTemplate;
    private final ServiceManagerProperties serviceManagerProperties;
    private final ServiceManagerTokenService tokenService;

    public ServiceManagerResourceResponse createServiceInstance(ServiceManagerCreateInstanceRequest request) {
        HttpEntity<ServiceManagerCreateInstanceRequest> entity = new HttpEntity<>(request, authorizedJsonHeaders());

        ResponseEntity<ServiceManagerResourceResponse> response = restTemplate.exchange(
                serviceManagerProperties.url() + Text.INSTANCES_PATH,
                HttpMethod.POST,
                entity,
                ServiceManagerResourceResponse.class
        );

        return response.getBody();
    }

    public ServiceManagerBindingResponse createServiceBinding(ServiceManagerCreateBindingRequest request) {
        HttpEntity<ServiceManagerCreateBindingRequest> entity = new HttpEntity<>(request, authorizedJsonHeaders());

        ResponseEntity<ServiceManagerBindingResponse> response = restTemplate.exchange(
                serviceManagerProperties.url() + Text.BINDINGS_PATH,
                HttpMethod.POST,
                entity,
                ServiceManagerBindingResponse.class
        );

        return response.getBody();
    }

    public void deleteServiceBinding(String bindingId) {
        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        restTemplate.exchange(
                serviceManagerProperties.url() + Text.BINDINGS_PATH + Text.SLASH + bindingId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );
    }

    public void deleteServiceInstance(String instanceId) {
        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        restTemplate.exchange(
                serviceManagerProperties.url() + Text.INSTANCES_PATH + Text.SLASH + instanceId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );
    }

    private HttpHeaders authorizedJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(Text.AUTHORIZATION, Text.BEARER + tokenService.getAccessToken());
        return headers;
    }
}