package com.example.lms.tenant.cloud.client;

import com.example.lms.tenant.cloud.config.properties.ServiceManagerProperties;
import com.example.lms.tenant.cloud.dto.ServiceInstanceListResponse;
import com.example.lms.tenant.cloud.dto.ServiceManagerBindingListResponse;
import com.example.lms.tenant.cloud.dto.ServiceManagerBindingResponse;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateBindingRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateInstanceRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerResourceResponse;
import com.example.lms.tenant.cloud.service.ServiceManagerTokenService;
import com.example.lms.util.text.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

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
                    serviceManagerProperties.url() + ServiceManagerConstants.INSTANCES_PATH,
                    HttpMethod.POST,
                    entity,
                    ServiceManagerResourceResponse.class
            );

            log.info(
                    "Service Manager instance create response: name={}, status={}, body={}",
                    request.name(),
                    response.getStatusCode(),
                    response.getBody()
            );

            if (response.getStatusCode() == ACCEPTED || response.getStatusCode() == CREATED) {
                return pollInstanceUntilReady(request.name());
            }

            ServiceManagerResourceResponse body = response.getBody();

            if (isNull(body)) {
                throw new IllegalStateException(
                        ServiceManagerConstants.SERVICE_MANAGER_RETURNED_EMPTY_BODY_FOR_INSTANCE_CREATION + request.name()
                );
            }

            if (isNull(body.id()) || body.id().isBlank()) {
                throw new IllegalStateException(
                        ServiceManagerConstants.SERVICE_MANAGER_RETURNED_INSTANCE_RESPONSE_WITHOUT_ID + request.name()
                );
            }

            if (!body.ready() || !body.usable()) {
                return pollInstanceUntilReady(request.name());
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

        log.info(
                "Creating Service Manager binding: name={}, serviceInstanceId={}",
                request.name(),
                request.serviceInstanceId()
        );

        HttpEntity<ServiceManagerCreateBindingRequest> entity =
                new HttpEntity<>(request, authorizedJsonHeaders());

        try {
            ResponseEntity<ServiceManagerBindingResponse> response = restTemplate.exchange(
                    serviceManagerProperties.url() + ServiceManagerConstants.BINDINGS_PATH,
                    HttpMethod.POST,
                    entity,
                    ServiceManagerBindingResponse.class
            );

            log.info(
                    "Service Manager binding create response: name={}, serviceInstanceId={}, status={}, body={}",
                    request.name(),
                    request.serviceInstanceId(),
                    response.getStatusCode(),
                    response.getBody()
            );

            if (response.getStatusCode() == ACCEPTED || response.getStatusCode() == CREATED) {
                return pollBindingUntilReady(request.name());
            }

            ServiceManagerBindingResponse body = response.getBody();

            if (isNull(body)) {
                throw new IllegalStateException(
                        ServiceManagerConstants.SERVICE_MANAGER_RETURNED_EMPTY_BODY_FOR_BINDING_CREATION + request.name()
                );
            }

            if (isNull(body.id()) || body.id().isBlank()) {
                throw new IllegalStateException(
                        ServiceManagerConstants.SERVICE_MANAGER_RETURNED_BINDING_RESPONSE_WITHOUT_ID + request.name()
                );
            }

            if (isNull(body.credentials()) || body.credentials().isEmpty()) {
                return pollBindingUntilReady(request.name());
            }

            log.info(
                    "Service Manager binding created: name={}, bindingId={}",
                    request.name(),
                    body.id()
            );

            return body;

        } catch (HttpStatusCodeException ex) {
            log.error(
                    "Service Manager binding create failed: name={}, serviceInstanceId={}, status={}, response={}",
                    request.name(),
                    request.serviceInstanceId(),
                    ex.getStatusCode(),
                    ex.getResponseBodyAsString(),
                    ex
            );
            throw ex;
        }
    }

    public void deleteServiceBinding(String bindingId) {
        if (isNull(bindingId) || bindingId.isBlank()) {
            throw new IllegalArgumentException(ServiceManagerConstants.SERVICE_MANAGER_INSTANCE_ID_MUST_NOT_BE_BLANK);
        }

        log.info("Deleting Service Manager binding: bindingId={}", bindingId);

        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        restTemplate.exchange(
                serviceManagerProperties.url() + ServiceManagerConstants.BINDINGS_PATH + CommonConstants.SLASH + bindingId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        log.info("Service Manager binding deleted: bindingId={}", bindingId);
    }

    public void deleteServiceInstance(String instanceId) {
        if (isNull(instanceId) || instanceId.isBlank()) {
            throw new IllegalArgumentException(ServiceManagerConstants.SERVICE_MANAGER_INSTANCE_ID_MUST_NOT_BE_BLANK);
        }

        log.info("Deleting Service Manager instance: instanceId={}", instanceId);

        HttpEntity<Void> entity = new HttpEntity<>(authorizedJsonHeaders());

        restTemplate.exchange(
                serviceManagerProperties.url() + ServiceManagerConstants.INSTANCES_PATH + CommonConstants.SLASH + instanceId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        log.info("Service Manager instance deleted: instanceId={}", instanceId);
    }

    private void validateCreateInstanceRequest(ServiceManagerCreateInstanceRequest request) {
        if (isNull(request)) {
            throw new IllegalArgumentException(ServiceManagerConstants.SERVICE_MANAGER_CREATE_INSTANCE_REQUEST_MUST_NOT_BE_NULL);
        }

        if (isNull(request.name()) || request.name().isBlank()) {
            throw new IllegalStateException(ServiceManagerConstants.SERVICE_MANAGER_INSTANCE_NAME_IS_MISSING);
        }

        if (isNull(request.servicePlanId()) || request.servicePlanId().isBlank()) {
            throw new IllegalStateException(ServiceManagerConstants.SERVICE_MANAGER_SERVICE_PLAN_ID_IS_MISSING);
        }

        if (isNull(request.spaceGuid()) || request.spaceGuid().isBlank()) {
            throw new IllegalStateException(ServiceManagerConstants.SERVICE_MANAGER_SPACE_GUID_IS_MISSING);
        }
    }

    private void validateCreateBindingRequest(ServiceManagerCreateBindingRequest request) {
        if (isNull(request)) {
            throw new IllegalArgumentException(ServiceManagerConstants.SERVICE_MANAGER_CREATE_BINDING_REQUEST_MUST_NOT_BE_NULL);
        }

        if (isNull(request.name()) || request.name().isBlank()) {
            throw new IllegalStateException(ServiceManagerConstants.SERVICE_MANAGER_BINDING_NAME_IS_MISSING);
        }

        if (isNull(request.serviceInstanceId()) || request.serviceInstanceId().isBlank()) {
            throw new IllegalStateException(ServiceManagerConstants.SERVICE_MANAGER_SERVICE_INSTANCE_ID_IS_MISSING);
        }
    }

    private HttpHeaders authorizedJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(APPLICATION_JSON);
        headers.setBearerAuth(tokenService.getAccessToken());
        return headers;
    }

    private ServiceManagerResourceResponse pollInstanceUntilReady(String instanceName) {
        for (int attempt = 1; attempt <= ServiceManagerConstants.INSTANCE_POLL_MAX_ATTEMPTS; attempt++) {
            ServiceManagerResourceResponse instance = findInstanceByName(instanceName);

            if (!isNull(instance)
                    && !isNull(instance.id())
                    && !instance.id().isBlank()
                    && instance.ready()
                    && instance.usable()) {

                log.info(
                        "Instance fully ready: name={}, instanceId={}, ready={}, usable={}",
                        instanceName,
                        instance.id(),
                        instance.ready(),
                        instance.usable()
                );
                return instance;
            }

            if (!isNull(instance)) {
                log.info(
                        "Instance not ready yet, retrying: name={}, attempt={}/{}, id={}, ready={}, usable={}",
                        instanceName,
                        attempt,
                        ServiceManagerConstants.INSTANCE_POLL_MAX_ATTEMPTS,
                        instance.id(),
                        instance.ready(),
                        instance.usable()
                );
            } else {
                log.info(
                        "Instance not found yet, retrying: name={}, attempt={}/{}",
                        instanceName,
                        attempt,
                        ServiceManagerConstants.INSTANCE_POLL_MAX_ATTEMPTS
                );
            }

            if (attempt < ServiceManagerConstants.INSTANCE_POLL_MAX_ATTEMPTS) {
                sleep(ServiceManagerConstants.POLL_SLEEP_MS, ServiceManagerConstants.INSTANCE, instanceName);
            }
        }

        throw new IllegalStateException("Timed out waiting for instance readiness: " + instanceName);
    }

    private ServiceManagerResourceResponse findInstanceByName(String instanceName) {
        var url = serviceManagerProperties.url() + ServiceManagerConstants.INSTANCES_PATH;

        try {
            ResponseEntity<ServiceInstanceListResponse> response =
                    restTemplate.exchange(
                            url,
                            GET,
                            new HttpEntity<>(authorizedJsonHeaders()),
                            ServiceInstanceListResponse.class
                    );

            ServiceInstanceListResponse body = response.getBody();

            if (isNull(body) || CollectionUtils.isEmpty(body.items())) {
                return null;
            }

            return body.items().stream()
                    .filter(instance -> instanceName.equals(instance.name()))
                    .findFirst()
                    .orElse(null);

        } catch (RestClientResponseException e) {
            throw new IllegalStateException(ServiceManagerConstants.FAILED_TO_QUERY_SERVICE_INSTANCES + instanceName, e);
        }
    }

    private ServiceManagerBindingResponse pollBindingUntilReady(String bindingName) {
        for (int attempt = 1; attempt <= ServiceManagerConstants.BINDING_POLL_MAX_ATTEMPTS; attempt++) {
            ServiceManagerBindingResponse binding = findBindingByName(bindingName);

            if (!isNull(binding)
                    && !isNull(binding.id())
                    && !binding.id().isBlank()
                    && !isNull(binding.credentials())
                    && !binding.credentials().isEmpty()) {

                log.info("Binding fully ready: name={}, bindingId={}", bindingName, binding.id());
                return binding;
            }

            log.info(
                    "Binding not fully ready yet, retrying: name={}, attempt={}/{}",
                    bindingName,
                    attempt,
                    ServiceManagerConstants.BINDING_POLL_MAX_ATTEMPTS
            );

            if (attempt < ServiceManagerConstants.BINDING_POLL_MAX_ATTEMPTS) {
                sleep(ServiceManagerConstants.POLL_SLEEP_MS, ServiceManagerConstants.BINDING, bindingName);
            }
        }

        throw new IllegalStateException(ServiceManagerConstants.TIMED_OUT_WAITING_FOR_BINDING_CREDENTIALS + bindingName);
    }

    private ServiceManagerBindingResponse findBindingByName(String bindingName) {
        var url = serviceManagerProperties.url() + ServiceManagerConstants.BINDINGS_PATH;

        try {
            ResponseEntity<ServiceManagerBindingListResponse> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            new HttpEntity<>(authorizedJsonHeaders()),
                            ServiceManagerBindingListResponse.class
                    );

            ServiceManagerBindingListResponse body = response.getBody();

            if (isNull(body) || CollectionUtils.isEmpty(body.items())) {
                return null;
            }

            return body.items().stream()
                    .filter(binding -> bindingName.equals(binding.name()))
                    .findFirst()
                    .orElse(null);

        } catch (RestClientResponseException e) {
            throw new IllegalStateException(ServiceManagerConstants.FAILED_TO_QUERY_SERVICE_BINDINGS + bindingName, e);
        }
    }

    private void sleep(long sleepMs, String resourceType, String resourceName) {
        try {
            Thread.sleep(sleepMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    ServiceManagerConstants.POLLING_INTERRUPTED_FOR + resourceType + CommonConstants.TWO_POINTS + resourceName,
                    e
            );
        }
    }
}