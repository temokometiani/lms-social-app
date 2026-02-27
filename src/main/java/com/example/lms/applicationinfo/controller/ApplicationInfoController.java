package com.example.lms.applicationinfo.controller;

import com.example.lms.applicationinfo.dto.ApplicationInfoResponse;
import com.example.lms.applicationinfo.service.ApplicationInfoService;
import com.example.lms.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("cloud")
@RequiredArgsConstructor
public class ApplicationInfoController {

    private final ApplicationInfoService service;

    @GetMapping("/api/v1/application-info")
    @PreAuthorize("hasAuthority(T(com.example.lms.enums.Role).ADMIN.name())")
    public ApplicationInfoResponse getInfo() {
        return service.getApplicationInfo();
    }
}