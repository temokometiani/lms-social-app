package com.example.lms.tenant.cloud.client;

import com.example.lms.tenant.cloud.config.properties.ServiceManagerProperties;
import com.example.lms.tenant.cloud.dto.ServiceManagerBindingResponse;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateBindingRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateInstanceRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerResourceResponse;
import com.example.lms.tenant.cloud.service.ServiceManagerTokenService;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@Profile("cloud")
@RequiredArgsConstructor
public class ServiceManagerClient {

    private final RestTemplate restTemplate;
    private final ServiceManagerProperties serviceManagerProperties;
    private final ServiceManagerTokenService tokenService;

    public ServiceManagerResourceResponse createServiceInstance(ServiceManagerCreateInstanceRequest request) {
        log.info("Creating Service Manager instance: name={}", request.name());

        HttpEntity<ServiceManagerCreateInstanceRequest> entity = new HttpEntity<>(request, authorizedJsonHeaders());

        ResponseEntity<ServiceManagerResourceResponse> response = restTemplate.exchange(
                serviceManagerProperties.url() + Text.INSTANCES_PATH,
                HttpMethod.POST,
                entity,
                ServiceManagerResourceResponse.class
        );

        ServiceManagerResourceResponse body = response.getBody();

        if (isNull(body)) {
            log.warn("Service Manager instance create returned null body: name={}", request.name());
        } else {
            log.info("Service Manager instance create finished: name={}, instanceId={}", request.name(), body.id());
        }

        return body;
    }

    public ServiceManagerBindingResponse createServiceBinding(ServiceManagerCreateBindingRequest request) {
        log.info("Creating Service Manager binding: name={}, instanceId={}", request.name(), request.service_instance_id());

        HttpEntity<ServiceManagerCreateBindingRequest> entity = new HttpEntity<>(request, authorizedJsonHeaders());

        ResponseEntity<ServiceManagerBindingResponse> response = restTemplate.exchange(
                serviceManagerProperties.url() + Text.BINDINGS_PATH,
                HttpMethod.POST,
                entity,
                ServiceManagerBindingResponse.class
        );

        ServiceManagerBindingResponse body = response.getBody();

        if (isNull(body)) {
            log.warn("Service Manager binding create returned null body: name={}", request.name());
        } else {
            log.info("Service Manager binding create finished: name={}, bindingId={}", request.name(), body.id());
        }

        return body;
    }

    public void deleteServiceBinding(String bindingId) {
        log.info("Deleting Service Manager binding: bindingId={}", bindingId);

        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        try {
            restTemplate.exchange(
                    serviceManagerProperties.url() + Text.BINDINGS_PATH + Text.SLASH + bindingId,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );

            log.info("Service Manager binding delete finished: bindingId={}", bindingId);
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Service Manager binding already deleted: bindingId={}", bindingId);
        }
    }

    public void deleteServiceInstance(String instanceId) {
        log.info("Deleting Service Manager instance: instanceId={}", instanceId);

        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        try {
            restTemplate.exchange(
                    serviceManagerProperties.url() + Text.INSTANCES_PATH + Text.SLASH + instanceId,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );

            log.info("Service Manager instance delete finished: instanceId={}", instanceId);
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Service Manager instance already deleted: instanceId={}", instanceId);
        }
    }

    private HttpHeaders authorizedJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(Text.AUTHORIZATION, Text.BEARER + tokenService.getAccessToken());
        return headers;
    }

    private boolean isNull(Object object) {
        return isNull(object);
    }
}