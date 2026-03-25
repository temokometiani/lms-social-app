package com.example.lms.tenant.cloud.db.util;

import com.example.lms.util.text.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TenantJdbcUrlResolver {

    public String resolve(String jdbcUrl, String schema) {
        if (!StringUtils.hasText(jdbcUrl)) {
            throw new IllegalArgumentException(DatabaseConstants.JDBC_URL_MUST_NOT_BE_EMPTY);
        }

        if (!StringUtils.hasText(schema)) {
            throw new IllegalArgumentException(DatabaseConstants.SCHEMA_MUST_NOT_BE_EMPTY);
        }

        String normalizedSchema = schema.trim();

        if (jdbcUrl.contains(DatabaseConstants.CURRENT_SCHEMA)) {
            return jdbcUrl.replaceAll("currentschema=[^&;]*", DatabaseConstants.CURRENT_SCHEMA + normalizedSchema);
        }

        StringBuilder builder = new StringBuilder(jdbcUrl);

        if (jdbcUrl.contains(CommonConstants.QUESTION_MARK)) {
            builder.append(CommonConstants.AND_MARK);
        } else {
            builder.append(CommonConstants.QUESTION_MARK)
                    .append(DatabaseConstants.ENCRYPT)
                    .append(CommonConstants.AND_MARK)
                    .append(DatabaseConstants.VALIDATE_CERTIFICATE)
                    .append(CommonConstants.AND_MARK);
        }

        builder.append(DatabaseConstants.CURRENT_SCHEMA).append(normalizedSchema);

        return builder.toString();
    }
}