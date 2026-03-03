package com.example.lms.saas.service;

import com.example.lms.saas.config.SaasAppRouterProperties;
import com.example.lms.saas.dto.SaasSubscriptionRequest;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import static java.util.Objects.isNull;

@Slf4j
@Profile("cloud")
@Service
@RequiredArgsConstructor
public class SaasProvisioningService {

    private final SaasAppRouterProperties props;

    public SaasSubscriptionResponse subscribe(String tenantId, SaasSubscriptionRequest request) {
        String subdomain = resolveSubdomain(request);

        log.info("Tenant subscribed: tenantId={}, subdomain={}", tenantId, subdomain);

        String host = subdomain + "-" + props.appName();
        String url = "https://" + host + "." + props.domain() + normalizePath(props.step2Endpoint());

        return SaasSubscriptionResponse.of(url);
    }

    public void unsubscribe(String tenantId) {
        log.info("Tenant unsubscribed: tenantId={}", tenantId);
    }

    private String resolveSubdomain(SaasSubscriptionRequest request) {
        if (isNull(request)) {
            throw new IllegalArgumentException("Subscription request body is missing");
        }

        String subdomain = request.tenantSubdomain();
        if (!StringUtils.hasText(subdomain)) {
            throw new IllegalArgumentException("Missing tenant subdomain (subscribedSubdomain/subdomain)");
        }

        return subdomain;
    }

    private String normalizePath(String path) {
        if (!StringUtils.hasText(path)){
            return "";
        }
        return path.startsWith("/") ? path : "/" + path;
    }
}