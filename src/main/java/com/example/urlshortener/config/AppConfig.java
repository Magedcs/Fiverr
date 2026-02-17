package com.example.urlshortener.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Application configuration
 */
@Configuration
@EnableTransactionManagement
public class AppConfig {

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    /**
     * Bean for the base URL
     */
    @Bean
    public String baseUrl() {
        return baseUrl;
    }
}