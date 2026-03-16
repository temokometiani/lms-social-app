package com.example.lms.btp.destination;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
public class CurrentJwtTokenService {

    public String getRequiredTokenValue() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (isNull(authentication)) {
            throw new IllegalStateException("Authentication is missing in security context");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof Jwt jwt)) {
            throw new IllegalStateException("Authenticated principal is not a Jwt");
        }

        String tokenValue = jwt.getTokenValue();

        if (isNull(tokenValue)) {
            throw new IllegalStateException("JWT token value is missing");
        }

        if (tokenValue.isBlank()) {
            throw new IllegalStateException("JWT token value is blank");
        }

        return tokenValue;
    }
}