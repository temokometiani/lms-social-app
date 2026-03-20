package com.example.lms.tenant.cloud.client;

import com.example.lms.tenant.cloud.config.properties.ServiceManagerProperties;
import com.example.lms.tenant.cloud.dto.*;
import com.example.lms.tenant.cloud.service.CloudTenantResourceNameService;
import com.example.lms.tenant.cloud.service.ServiceManagerTokenService;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static java.util.Objects.isNull;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpStatus.ACCEPTED;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@Slf4j
@Component
@Profile("cloud")
@RequiredArgsConstructor
public class ServiceManagerClient {

    private final RestTemplate restTemplate;
    private final ServiceManagerProperties serviceManagerProperties;
    private final ServiceManagerTokenService tokenService;
    private final ServiceManagerTokenService serviceManagerTokenService;
    private static final String QUERY_FILTER_BY_NAME = "?fieldQuery=name eq '%s'";
    private final CloudTenantResourceNameService cloudTenantResourceNameService;

    public ServiceManagerResourceResponse createServiceInstance(ServiceManagerCreateInstanceRequest request) {
        validateCreateInstanceRequest(request);

        log.info(
                "Creating Service Manager instance: name={}, servicePlanId={}, spaceGuid={}",
                request.name(),
                request.servicePlanId(),
                request.spaceGuid()
        );

        HttpEntity<ServiceManagerCreateInstanceRequest> entity =
                new HttpEntity<>(request, authorizedJsonHeaders());

        try {
            ResponseEntity<ServiceManagerResourceResponse> response = restTemplate.exchange(
                    serviceManagerProperties.url() + Text.INSTANCES_PATH,
                    HttpMethod.POST,
                    entity,
                    ServiceManagerResourceResponse.class
            );

            log.info(
                    "Service Manager instance create response: name={}, status={}. body={}",
                    request.name(),
                    response.getStatusCode(),
                    response.getBody()
            );

            if (response.getStatusCode() == CREATED) {
                return response.getBody();
            }
            if (response.getStatusCode() == ACCEPTED) {
                return pollInstanceByName(cloudTenantResourceNameService.buildInstanceName(request.tenantId()));
            }

            ServiceManagerResourceResponse body = response.getBody();

            if (isNull(body)) {
                throw new IllegalStateException(
                        "Service Manager returned empty body for instance creation: " + request.name()
                );
            }

            if (isNull(body.id()) || body.id().isBlank()) {
                throw new IllegalStateException(
                        "Service Manager returned instance response without id: " + request.name()
                );
            }

            log.info(
                    "Service Manager instance created: name={}, instanceId={}",
                    request.name(),
                    body.id()
            );

            return body;

        } catch (HttpStatusCodeException ex) {
            log.error(
                    "Service Manager instance create failed: name={}, status={}, response={}",
                    request.name(),
                    ex.getStatusCode(),
                    ex.getResponseBodyAsString(),
                    ex
            );
            throw ex;
        }
    }
    public ServiceManagerBindingResponse createServiceBinding(ServiceManagerCreateBindingRequest request) {
        validateCreateBindingRequest(request);

        log.info("Creating Service Manager binding: name={}, serviceInstanceId={}",
                request.name(),
                request.serviceInstanceId()
        );

        HttpEntity<ServiceManagerCreateBindingRequest> entity =
                new HttpEntity<>(request, authorizedJsonHeaders());

        try {
            ResponseEntity<ServiceManagerBindingResponse> response = restTemplate.exchange(
                    serviceManagerProperties.url() + Text.BINDINGS_PATH,
                    HttpMethod.POST,
                    entity,
                    ServiceManagerBindingResponse.class
            );

            log.info(
                    "Service Manager binding create response: name={}, status={}",
                    request.name(),
                    response.getStatusCode()
            );

            if (response.getStatusCode() == CREATED) {
                return response.getBody();
            }

            if (response.getStatusCode() == ACCEPTED) {
                pollBindingByName(request.name());
                return findBindingByName(request.name());
            }

            ServiceManagerBindingResponse body = response.getBody();

            if (isNull(body)) {
                throw new IllegalStateException(
                        "Service Manager returned empty body for binding creation: " + request.name()
                );
            }

            if (isNull(body.id()) || body.id().isBlank()) {
                throw new IllegalStateException(
                        "Service Manager returned binding response without id: " + request.name()
                );
            }

            return body;

        } catch (HttpStatusCodeException ex) {
            log.error(
                    "Service Manager binding create failed: name={}, status={}, response={}",
                    request.name(),
                    ex.getStatusCode(),
                    ex.getResponseBodyAsString(),
                    ex
            );
            throw ex;
        }
    }

    public void deleteServiceBinding(String bindingId) {
        if (isNull(bindingId) || bindingId.isBlank()) {
            throw new IllegalArgumentException("Service Manager bindingId must not be blank");
        }

        log.info("Deleting Service Manager binding: bindingId={}", bindingId);

        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        restTemplate.exchange(
                serviceManagerProperties.url() + Text.BINDINGS_PATH + Text.SLASH + bindingId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        log.info("Service Manager binding deleted: bindingId={}", bindingId);
    }

    public void deleteServiceInstance(String instanceId) {
        if (isNull(instanceId) || instanceId.isBlank()) {
            throw new IllegalArgumentException("Service Manager instanceId must not be blank");
        }

        log.info("Deleting Service Manager instance: instanceId={}", instanceId);

        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        restTemplate.exchange(
                serviceManagerProperties.url() + Text.INSTANCES_PATH + Text.SLASH + instanceId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        log.info("Service Manager instance deleted: instanceId={}", instanceId);
    }

    private void validateCreateInstanceRequest(ServiceManagerCreateInstanceRequest request) {
        if (isNull(request)) {
            throw new IllegalArgumentException("Service Manager create instance request must not be null");
        }

        if (isNull(request.name()) || request.name().isBlank()) {
            throw new IllegalStateException("Service Manager instance name is missing");
        }

        if (isNull(request.servicePlanId()) || request.servicePlanId().isBlank()) {
            throw new IllegalStateException("Service Manager service_plan_id is missing");
        }

        if (isNull(request.spaceGuid()) || request.spaceGuid().isBlank()) {
            throw new IllegalStateException("Service Manager space_guid is missing");
        }
    }

    private void validateCreateBindingRequest(ServiceManagerCreateBindingRequest request) {
        if (isNull(request)) {
            throw new IllegalArgumentException("Service Manager create binding request must not be null");
        }

        if (isNull(request.name()) || request.name().isBlank()) {
            throw new IllegalStateException("Service Manager binding name is missing");
        }

        if (isNull(request.serviceInstanceId()) || request.serviceInstanceId().isBlank()) {
            throw new IllegalStateException("Service Manager service_instance_id is missing");
        }
    }

    private HttpHeaders authorizedJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(APPLICATION_JSON);
        headers.set(Text.AUTHORIZATION, Text.BEARER + tokenService.getAccessToken());
        return headers;
    }

    private ServiceManagerResourceResponse pollInstanceByName(String instanceName) {
        int maxAttempts = 10;
        long sleepMs = 8000;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            ServiceManagerResourceResponse instance = findInstanceByName(instanceName);

            if (instance != null
                    && instance.usable()
                    && instance.id() != null
                    && !instance.id().isBlank()) {
                return instance;
            }

            log.info("Instance not ready yet, retrying: name={}, attempt={}/{}",
                    instanceName, attempt, maxAttempts);

            if (attempt < maxAttempts) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Polling interrupted for instance: " + instanceName, e);
                }
            }
        }

        throw new IllegalStateException("Timed out waiting for instance: " + instanceName);
    }

    private ServiceManagerResourceResponse findInstanceByName(String instanceName) {
        String encodedName = java.net.URLEncoder.encode(instanceName, java.nio.charset.StandardCharsets.UTF_8);

        var url =
                serviceManagerProperties.url()
                        + Text.INSTANCES_PATH
                        + String.format(QUERY_FILTER_BY_NAME, encodedName);

        try {
            ResponseEntity<ServiceInstanceListResponse> response =
                    restTemplate.exchange(
                            url,
                            GET,
                            new HttpEntity<>(buildHeaders()),
                            ServiceInstanceListResponse.class
                    );

            ServiceInstanceListResponse body = response.getBody();

            if (Objects.nonNull(body) && !CollectionUtils.isEmpty(body.items())) {
                return body.items().get(0);
            }

            return null;

        } catch (RestClientResponseException e) {
            throw new IllegalStateException("Failed to query service instances: " + instanceName, e);
        }
    }

    private HttpHeaders buildHeaders() {
        var headers = new HttpHeaders();
        headers.setContentType(APPLICATION_JSON);
        headers.setBearerAuth(serviceManagerTokenService.getAccessToken());
        return headers;
    }

    private String pollBindingByName(String bindingName) {
        int maxAttempts = 10;
        long sleepMs = 7000;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            ServiceManagerBindingResponse binding = findBindingByName(bindingName);

            if (binding != null
                    && binding.id() != null
                    && !binding.id().isBlank()) {

                log.info("Binding became available: name={}, bindingId={}", bindingName, binding.id());
                return binding.id();
            }

            log.info("Binding not ready yet, retrying: name={}, attempt={}/{}",
                    bindingName, attempt, maxAttempts);

            if (attempt < maxAttempts) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Polling interrupted for binding: " + bindingName, e);
                }
            }
        }

        throw new IllegalStateException("Timed out waiting for binding: " + bindingName);
    }


    private ServiceManagerBindingResponse findBindingByName(String bindingName) {
        String encodedName = URLEncoder.encode(bindingName, StandardCharsets.UTF_8);

        var url = serviceManagerProperties.url()
                + Text.BINDINGS_PATH
                + String.format(QUERY_FILTER_BY_NAME, encodedName);

        try {
            ResponseEntity<ServiceManagerBindingListResponse> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            new HttpEntity<>(buildHeaders()),
                            ServiceManagerBindingListResponse.class
                    );

            ServiceManagerBindingListResponse body = response.getBody();

            if (body == null || CollectionUtils.isEmpty(body.items())) {
                return null;
            }

            return body.items().get(0);

        } catch (RestClientResponseException e) {
            throw new IllegalStateException("Failed to query service bindings: " + bindingName, e);
        }
    }
}