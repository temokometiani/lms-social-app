package com.example.lms.tenant.cloud.db.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
@Profile("cloud")
public class ProviderDataSourceConfig {

    @Bean
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties providerDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "providerDataSource")
    @Primary
    public DataSource providerDataSource() {
        DataSourceProperties properties = providerDataSourceProperties();
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean(name = "providerJdbcTemplate")
    public JdbcTemplate providerJdbcTemplate(
            @Qualifier("providerDataSource") DataSource providerDataSource
    ) {
        return new JdbcTemplate(providerDataSource);
    }
}