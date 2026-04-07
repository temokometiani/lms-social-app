package com.example.lms.applicationinfo.service;

import com.example.lms.applicationinfo.dto.ApplicationInfoResponse;
import com.example.lms.applicationinfo.model.XsuaaCredentials;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import com.example.lms.util.text.*;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class ApplicationInfoService {

    private final XsuaaBindingService xsuaaBindingService;

    public ApplicationInfoResponse getApplicationInfo() {
        XsuaaCredentials xcredentials = xsuaaBindingService.readCredentials();

        String tokenUrl = xcredentials.url() + HttpConstants .OAUTH_TOKEN_PATH;

        return new ApplicationInfoResponse(
                tokenUrl,
                xcredentials.clientId(),
                xcredentials.clientSecret()
        );
    }
}