package com.example.lms.tenant.cloud.db.util;

import com.example.lms.util.text.Text;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TenantJdbcUrlResolver {

    public String resolve(String jdbcUrl, String schema) {
        if (!StringUtils.hasText(jdbcUrl)) {
            throw new IllegalArgumentException(Text.JDBC_URL_MUST_NOT_BE_EMPTY);
        }

        if (!StringUtils.hasText(schema)) {
            throw new IllegalArgumentException(Text.SCEHAM_MUST_NOT_BE_EMPTY);
        }

        String normalizedSchema = schema.trim();

        if (jdbcUrl.contains(Text.CURRENT_SCHEMA)) {
            return jdbcUrl.replaceAll("currentschema=[^&;]*", Text.CURRENT_SCHEMA + normalizedSchema);
        }

        if (jdbcUrl.contains("?")) {
            return jdbcUrl + "&" + Text.CURRENT_SCHEMA + normalizedSchema;
        }

        return jdbcUrl
                + "?"
                + Text.ENCRYPT
                + "&"
                + Text.VALIDATE_CERTIFICATE
                + "&"
                + Text.CURRENT_SCHEMA
                + normalizedSchema;
    }
}