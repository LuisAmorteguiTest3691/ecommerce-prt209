package com.thomasgreg.ecommerce.infrastructure.externalservices.security.configurations;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt-configuration")
public record JwtConfiguration(
        String validIssuer,
        String validAudience,
        String secretKey,
        int expirationMinutes
) {
}