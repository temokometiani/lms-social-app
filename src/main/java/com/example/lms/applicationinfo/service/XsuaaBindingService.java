package com.example.lms.applicationinfo.service;

import com.example.lms.applicationinfo.config.security.properties.XsuaaProperties;
import com.example.lms.applicationinfo.model.XsuaaCredentials;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;


@Service
@Profile("cloud")
@RequiredArgsConstructor
public class XsuaaBindingService {

    private final XsuaaProperties xsuaaProperties;

    public XsuaaCredentials readCredentials() {
        return new XsuaaCredentials(
                xsuaaProperties.url(),
                xsuaaProperties.clientId(),
                xsuaaProperties.clientSecret()
        );
    }
}