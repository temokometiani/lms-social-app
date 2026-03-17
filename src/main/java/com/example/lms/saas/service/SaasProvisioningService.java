package com.example.lms.saas.service;

import com.example.lms.btp.destination.DestinationServiceProperties;
import com.example.lms.saas.config.SaasAppRouterProperties;
import com.example.lms.saas.dto.SaasDependencyResponse;
import com.example.lms.saas.dto.SaasSubscriptionRequest;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import com.example.lms.tenant.cloud.service.CloudTenantSchemaProvisioningService;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import static java.util.Objects.isNull;
import java.util.List;

@Slf4j
@Profile("cloud")
@Service
@RequiredArgsConstructor
public class SaasProvisioningService {

    private final SaasAppRouterProperties properties;
    private final CloudTenantSchemaProvisioningService cloudTenantSchemaProvisioningService;
    private final DestinationServiceProperties destinationServiceProperties;

    public SaasSubscriptionResponse subscribe(String tenantId, SaasSubscriptionRequest request) {
        String subdomain = resolveSubdomain(request);

        log.info("Tenant subscribed: tenantId={}, subdomain={}", tenantId, subdomain);

        cloudTenantSchemaProvisioningService.subscribe(tenantId, subdomain);

        String host = subdomain + Text.DASH + properties.appName();
        String url = Text.HTTPS_SCHEME
                + host
                + Text.POINT
                + properties.domain()
                + normalizePath(properties.step2Endpoint());

        return SaasSubscriptionResponse.of(url);
    }

    public void unsubscribe(String tenantId) {
        log.info("Tenant unsubscribed: tenantId={}", tenantId);

        cloudTenantSchemaProvisioningService.unsubscribe(tenantId);
    }

    public List<SaasDependencyResponse> getDependencies() {
        return List.of(
                new SaasDependencyResponse(destinationServiceProperties.xsappname())
        );
    }

    private String resolveSubdomain(SaasSubscriptionRequest request) {
        if (isNull(request)) {
            throw new IllegalArgumentException(Text.SUBSCRIPTION_REQUESTBODY_MISSING);
        }

        String subdomain = request.tenantSubdomain();
        if (!StringUtils.hasText(subdomain)) {
            throw new IllegalArgumentException(Text.MISSING_TENANT_SUBDOMAIN);
        }

        return subdomain;
    }

    private String normalizePath(String path) {
        if (!StringUtils.hasText(path)) {
            return Text.EMPTY;
        }
        return path.startsWith(Text.SLASH) ? path : Text.SLASH + path;
    }
}