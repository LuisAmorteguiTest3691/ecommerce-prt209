package com.thomasgreg.ecommerce.infrastructure.externalservices.audit.services;

import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;
import com.thomasgreg.ecommerce.domain.audit.interfaces.repositories.AuditLogRepository;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.stream.Collectors;

public class AuditServiceImpl implements AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditLogRepository auditLogRepository;
    private final CurrentUserService currentUserService;

    public AuditServiceImpl(AuditLogRepository auditLogRepository, CurrentUserService currentUserService) {
        this.auditLogRepository = auditLogRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    public void register(short auditActionId, String entityName, Object entityId, Map<String, Object> newValues) {
        register(currentUserService.getUserId(), auditActionId, entityName, entityId, newValues);
    }

    @Override
    public void register(Integer userId, short auditActionId, String entityName, Object entityId,
                         Map<String, Object> newValues) {
        try {
            auditLogRepository.add(new AuditLog(
                    userId,
                    auditActionId,
                    entityName,
                    String.valueOf(entityId),
                    null,
                    toJson(newValues),
                    null,
                    LocalDateTime.now(ZoneOffset.UTC)));
        } catch (RuntimeException exception) {
            log.warn("No fue posible registrar la auditoría de {} {}", entityName, entityId, exception);
        }
    }

    private String toJson(Map<String, Object> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }

        return values.entrySet().stream()
                .map(entry -> quote(entry.getKey()) + ":" + toJsonValue(entry.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
    }

    private String toJsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }

        return quote(value.toString());
    }

    private String quote(String text) {
        StringBuilder builder = new StringBuilder("\"");
        for (char character : text.toCharArray()) {
            switch (character) {
                case '"' -> builder.append("\\\"");
                case '\\' -> builder.append("\\\\");
                case '\n' -> builder.append("\\n");
                case '\r' -> builder.append("\\r");
                case '\t' -> builder.append("\\t");
                default -> {
                    if (character < 0x20) {
                        builder.append(String.format("\\u%04x", (int) character));
                    } else {
                        builder.append(character);
                    }
                }
            }
        }

        return builder.append('"').toString();
    }
}
