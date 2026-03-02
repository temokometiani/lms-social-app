package com.example.lms.saas.service;

import com.example.lms.saas.config.SaasAppRouterProperties;
import com.example.lms.saas.dto.SaasSubscriptionRequest;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaasProvisioningService {

    private final SaasAppRouterProperties props;

    public SaasSubscriptionResponse onSubscribe(String tenantId, SaasSubscriptionRequest request) {
        String tenantSubdomain = request.tenantSubdomain();

        if (!StringUtils.hasText(tenantSubdomain)) {
            throw new IllegalArgumentException("Missing tenant subdomain (subscribedSubdomain/subdomain)");
        }

        log.info("Tenant subscribed. tenantId={}, subdomain={}", tenantId, tenantSubdomain);

        String approuterHost = tenantSubdomain + "-" + props.appName();
        String url = "https://" + approuterHost + "." + props.domain() + normalizePath(props.step2Endpoint());

        return SaasSubscriptionResponse.builder()
                .subscriptionUrl(url)
                .build();
    }

    public void onUnsubscribe(String tenantId) {
        log.info("Tenant unsubscribed. tenantId={}", tenantId);
    }

    private String normalizePath(String p) {
        if (!StringUtils.hasText(p)) return "";
        return p.startsWith("/") ? p : "/" + p;
    }
}