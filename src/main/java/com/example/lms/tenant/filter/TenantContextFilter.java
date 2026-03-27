package com.example.lms.tenant.filter;

import com.example.lms.tenant.context.TenantContext;
import com.example.lms.tenant.model.TenantInfo;
import com.example.lms.util.text.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;

@Component
public class TenantContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (Objects.nonNull(authentication) && authentication.getPrincipal() instanceof Jwt jwt) {
                String tenantId = jwt.getClaimAsString(SecurityConstants .CLAIM_ZID);
                String subdomain = jwt.getClaimAsString(SecurityConstants .CLAIM_SUBDOMAIN);

                if (Objects.nonNull(tenantId) || Objects.nonNull(subdomain)) {
                    TenantContext.set(new TenantInfo(tenantId, subdomain));
                }
            }

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}