package com.example.lms.tenant.controller;

import com.example.lms.tenant.context.TenantContext;
import com.example.lms.tenant.model.TenantInfo;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("cloud")
public class TenantDebugController {

    @GetMapping("/api/v1/tenant-info")
    public TenantInfo getTenantInfo() {
        return TenantContext.get();
    }
}