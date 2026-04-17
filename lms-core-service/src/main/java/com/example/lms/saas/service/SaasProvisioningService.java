package com.example.lms.saas.service;

import com.example.lms.btp.destination.SubscriberDestinationProvisioningService;
import com.example.lms.btp.smtp.SmtpDestinationProperties;
import com.example.lms.destination.config.DestinationServiceProperties;
import com.example.lms.saas.config.SaasAppRouterProperties;
import com.example.lms.saas.dto.SaasDependencyResponse;
import com.example.lms.saas.dto.SaasSubscriptionRequest;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import com.example.lms.tenant.cloud.dto.CloudTenantProvisioningResult;
import com.example.lms.tenant.cloud.service.CloudTenantSchemaProvisioningService;
import com.example.lms.util.text.CommonConstants;
import com.example.lms.util.text.SaasConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

import static java.util.Objects.isNull;

@Slf4j
@Profile("cloud")
@Service
@RequiredArgsConstructor
public class SaasProvisioningService {

    private final SaasAppRouterProperties properties;
    private final CloudTenantSchemaProvisioningService cloudTenantSchemaProvisioningService;
    private final DestinationServiceProperties destinationServiceProperties;
    private final SubscriberDestinationProvisioningService subscriberDestinationProvisioningService;
    private final SmtpDestinationProperties smtpDestinationProperties;

    public SaasSubscriptionResponse subscribe(String tenantId, SaasSubscriptionRequest request) {
        String subdomain = resolveSubdomain(request);

        log.info("Tenant subscribe started: tenantId={}, subdomain={}", tenantId, subdomain);

        CloudTenantProvisioningResult provisioningResult;

        try {
            provisioningResult = cloudTenantSchemaProvisioningService.subscribe(tenantId, subdomain);

            subscriberDestinationProvisioningService.createSubscriberSmtpDestination(
                    smtpDestinationProperties.destinationName()
            );

        } catch (Exception ex) {
            log.error("Tenant subscribe failed: tenantId={}, subdomain={}", tenantId, subdomain, ex);
            throw ex;
        }

        log.info(
                "Tenant subscribe finished: tenantId={}, instanceId={}, bindingId={}",
                provisioningResult.tenantId(),
                provisioningResult.serviceInstanceId(),
                provisioningResult.serviceBindingId()
        );

        String host = subdomain + CommonConstants.DASH + properties.appName();
        String url = UriComponentsBuilder.newInstance()
                .scheme("https")
                .host(host + CommonConstants.POINT + properties.domain())
                .path(normalizePath(properties.step2Endpoint()))
                .toUriString();

        return SaasSubscriptionResponse.of(url);
    }

    public void unsubscribe(String tenantId) {
        log.info("Tenant unsubscribe started: tenantId={}", tenantId);

        try {
            subscriberDestinationProvisioningService.deleteSubscriberSmtpDestination(
                    smtpDestinationProperties.destinationName()
            );

            cloudTenantSchemaProvisioningService.unsubscribe(tenantId);

        } catch (Exception ex) {
            log.error("Tenant unsubscribe failed: tenantId={}", tenantId, ex);
            throw ex;
        }

        log.info("Tenant unsubscribe finished: tenantId={}", tenantId);
    }

    public List<SaasDependencyResponse> getDependencies() {
        log.info(SaasConstants.SAAS_DEPENDENCIES_REQUESTED);

        return List.of(
                new SaasDependencyResponse(destinationServiceProperties.getClientId())
        );
    }

    private String resolveSubdomain(SaasSubscriptionRequest request) {
        if (isNull(request)) {
            throw new IllegalArgumentException(SaasConstants.SUBSCRIPTION_REQUESTBODY_MISSING);
        }

        String subdomain = request.tenantSubdomain();

        if (!StringUtils.hasText(subdomain)) {
            throw new IllegalArgumentException(SaasConstants.MISSING_TENANT_SUBDOMAIN);
        }

        return subdomain;
    }

    private String normalizePath(String path) {
        if (!StringUtils.hasText(path)) {
            return CommonConstants.EMPTY;
        }

        if (path.startsWith(CommonConstants.SLASH)) {
            return path;
        }

        return CommonConstants.SLASH + path;
    }
}