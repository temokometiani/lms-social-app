package com.example.lms.saas.controller;

import com.example.lms.saas.dto.SaasDependencyResponse;
import com.example.lms.saas.dto.SaasSubscriptionRequest;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import com.example.lms.saas.service.SaasProvisioningService;
import com.example.lms.tenant.context.TenantContext;
import com.example.lms.tenant.model.TenantInfo;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Profile("cloud")
@RequiredArgsConstructor
@RequestMapping("/callback/v1.0")
public class SaasProvisioningController {

    private final SaasProvisioningService service;

    @PutMapping("/tenants/{tenantId}")
    public ResponseEntity<SaasSubscriptionResponse> subscribe(
            @PathVariable String tenantId,
            @RequestBody(required = false) SaasSubscriptionRequest request
    ) {
        log.info("Received SaaS subscribe callback: tenantId={}", tenantId);

        try {
            TenantContext.set(new TenantInfo(tenantId, null));

            ResponseEntity<SaasSubscriptionResponse> response =
                    ResponseEntity.ok(service.subscribe(tenantId, request));

            log.info("SaaS subscribe callback finished successfully: tenantId={}", tenantId);

            return response;
        } catch (Exception ex) {
            log.error("SaaS subscribe callback failed: tenantId={}", tenantId, ex);
            throw ex;
        } finally {
            TenantContext.clear();
        }
    }

    @DeleteMapping("/tenants/{tenantId}")
    public ResponseEntity<Void> unsubscribe(@PathVariable String tenantId) {
        log.info("Received SaaS unsubscribe callback: tenantId={}", tenantId);

        try {
            TenantContext.set(new TenantInfo(tenantId, null));

            service.unsubscribe(tenantId);

            log.info("SaaS unsubscribe callback finished successfully: tenantId={}", tenantId);

            return ResponseEntity.ok().build();
        } catch (Exception ex) {
            log.error("SaaS unsubscribe callback failed: tenantId={}", tenantId, ex);
            throw ex;
        } finally {
            TenantContext.clear();
        }
    }

    @GetMapping("/dependencies")
    public ResponseEntity<List<SaasDependencyResponse>> getDependencies() {
        log.info(Text.RECIEVED_SAAS_DEPENDENCIES_CALLBACK);

        try {
            ResponseEntity<List<SaasDependencyResponse>> response =
                    ResponseEntity.ok(service.getDependencies());

            log.info(Text.SAAS_DEPENDENCIES_CALLBACK_FINISHED_SUCCESSFULLY);

            return response;
        } catch (Exception ex) {
            log.error(Text.SAAS_DEPENDENCIES_CALLBACK_FAILED, ex);
            throw ex;
        }
    }
}