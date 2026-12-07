package com.thomasgreg.ecommerce.infrastructure.persistence.config;

import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Configuration
@EnableJpaAuditing(
        auditorAwareRef = "auditorProvider",
        dateTimeProviderRef = "utcDateTimeProvider",
        modifyOnCreate = false
)
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorProvider(CurrentUserService currentUserService) {
        return () -> Optional.of(currentUserService.getUserName());
    }

    @Bean
    public DateTimeProvider utcDateTimeProvider() {
        return () -> Optional.of(LocalDateTime.now(ZoneOffset.UTC));
    }
}
