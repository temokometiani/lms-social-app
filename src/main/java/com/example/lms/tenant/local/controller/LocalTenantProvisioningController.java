package com.example.lms.tenant.local.controller;

import com.example.lms.tenant.local.dto.LocalTenantProvisioningResponse;
import com.example.lms.tenant.local.resolver.LocalTenantHeaderResolver;
import com.example.lms.tenant.local.service.LocalTenantProvisioningService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("local")
@RequiredArgsConstructor
@RequestMapping("/local/tenants")
public class LocalTenantProvisioningController {

    private final LocalTenantHeaderResolver localTenantHeaderResolver;
    private final LocalTenantProvisioningService localTenantProvisioningService;

    @PostMapping("/subscribe")
    public ResponseEntity<LocalTenantProvisioningResponse> subscribe(HttpServletRequest request) {
        String tenantId = localTenantHeaderResolver.resolveTenantId(request);

        return ResponseEntity.ok(localTenantProvisioningService.subscribe(tenantId));
    }

    @DeleteMapping("/unsubscribe")
    public ResponseEntity<LocalTenantProvisioningResponse> unsubscribe(HttpServletRequest request) {
        String tenantId = localTenantHeaderResolver.resolveTenantId(request);

        return ResponseEntity.ok(localTenantProvisioningService.unsubscribe(tenantId));
    }
}