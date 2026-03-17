package com.example.lms.saas.controller;

import com.example.lms.saas.dto.SaasDependencyResponse;
import com.example.lms.saas.dto.SaasSubscriptionRequest;
import com.example.lms.saas.dto.SaasSubscriptionResponse;
import com.example.lms.saas.service.SaasProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Profile("cloud")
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
        return ResponseEntity.ok(service.subscribe(tenantId, request));
    }

    // SaaS Provisioning unsubscribe callback
    @DeleteMapping("/{tenantId}")
    public ResponseEntity<Void> unsubscribe(@PathVariable String tenantId) {
        service.unsubscribe(tenantId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/dependencies")
    public ResponseEntity<List<SaasDependencyResponse>> getDependencies() {
        return ResponseEntity.ok(service.getDependencies());
    }
}