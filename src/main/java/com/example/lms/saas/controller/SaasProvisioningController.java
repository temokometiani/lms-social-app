package com.example.lms.saas.controller;

import com.example.lms.saas.dto.SaasSubscriptionRequest;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import com.example.lms.saas.service.SaasProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static java.util.Objects.isNull;

@RestController
@RequiredArgsConstructor
@RequestMapping("/callback/v1.0/tenants")
public class SaasProvisioningController {

    private final SaasProvisioningService service;

    // SaaS Provisioning subscription callback
    @PutMapping("/{tenantId}")
    public ResponseEntity<SaasSubscriptionResponse> subscribe(
            @PathVariable String tenantId,
            @RequestBody(required = false) SaasSubscriptionRequest request
    ) {
        if (isNull(request)) {
            request = new SaasSubscriptionRequest(null, null);
        }
        return ResponseEntity.ok(service.onSubscribe(tenantId, request));
    }

    // SaaS Provisioning unsubscribe callback
    @DeleteMapping("/{tenantId}")
    public ResponseEntity<Void> unsubscribe(@PathVariable String tenantId) {
        service.onUnsubscribe(tenantId);
        return ResponseEntity.ok().build();
    }
}