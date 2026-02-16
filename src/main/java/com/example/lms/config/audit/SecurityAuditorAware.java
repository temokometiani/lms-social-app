package com.example.lms.config.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component("auditorAware")
public class SecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return Optional.of("system");
        }

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();

            String email = jwt.getClaimAsString("email");
            if (email != null && !email.isBlank()) return Optional.of(email);

            String userName = jwt.getClaimAsString("user_name");
            if (userName != null && !userName.isBlank()) return Optional.of(userName);

            String preferred = jwt.getClaimAsString("preferred_username");
            if (preferred != null && !preferred.isBlank()) return Optional.of(preferred);

            String sub = jwt.getSubject();
            if (sub != null && !sub.isBlank()) return Optional.of(sub);
        }

        String name = auth.getName();
        return (name == null || name.isBlank()) ? Optional.of("system") : Optional.of(name);
    }
}

