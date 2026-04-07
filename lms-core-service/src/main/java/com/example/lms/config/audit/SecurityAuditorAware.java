package com.example.lms.config.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import org.apache.commons.lang3.StringUtils;
import java.util.Optional;

import static java.util.Objects.isNull;
import java.util.stream.Stream;

@Component("auditorAware")
public class SecurityAuditorAware implements AuditorAware<String> {

    private static final String MAIL = "email";
    private static final String ANONYMOUSUSER = "anonymousUser";
    private static final String SYSTEM = "system";
    private static final String USER_NAME = "user_name";
    private static final String PREFERRED_USERNAME = "preferred_username";


    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (isNull(auth) || !auth.isAuthenticated() || ANONYMOUSUSER.equals(auth.getPrincipal())) {
            return Optional.of(SYSTEM);
        }

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return firstNonBlank(
                    jwtAuth.getToken().getClaimAsString(PREFERRED_USERNAME),
                    jwtAuth.getToken().getClaimAsString(USER_NAME),
                    jwtAuth.getToken().getClaimAsString(MAIL),
                    jwtAuth.getToken().getSubject(),
                    auth.getName(),
                    SYSTEM
            );
        }

        return firstNonBlank(auth.getName(), SYSTEM);
    }

    private Optional<String> firstNonBlank(String... values) {
        return Stream.of(values)
                .filter(StringUtils::isNotBlank)
                .findFirst();
    }

}

