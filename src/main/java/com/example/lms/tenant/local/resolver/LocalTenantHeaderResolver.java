package com.example.lms.tenant.local.resolver;

import com.example.lms.util.text.Text;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;


@Component
@Profile("local")
public class LocalTenantHeaderResolver {

    public String resolveTenantId(HttpServletRequest request) {
        String tenantId = request.getHeader(Text.TENANT_HEADER);

        if (!StringUtils.hasText(tenantId)) {
            throw new IllegalArgumentException(Text.MISSING_TENANT_HEADER);
        }

        return tenantId.trim();
    }
}