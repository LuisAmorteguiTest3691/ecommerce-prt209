package com.thomasgreg.ecommerce.application.audit.dtos.response;

import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public record AuditLogResponse(
        Long id,
        Integer userId,
        String action,
        String entityName,
        String entityId,
        String oldValues,
        String newValues,
        OffsetDateTime occurredAt
) {

    public static AuditLogResponse from(AuditLog auditLog) {
        return new AuditLogResponse(
                auditLog.getId(),
                auditLog.getUserId(),
                actionCode(auditLog.getAuditActionId()),
                auditLog.getEntityName(),
                auditLog.getEntityId(),
                auditLog.getOldValues(),
                auditLog.getNewValues(),
                auditLog.getOccurredAt() == null ? null : auditLog.getOccurredAt().atOffset(ZoneOffset.UTC));
    }

    private static String actionCode(Short auditActionId) {
        if (auditActionId == null) {
            return null;
        }

        return switch (auditActionId) {
            case AuditAction.INSERT -> "INSERT";
            case AuditAction.UPDATE -> "UPDATE";
            case AuditAction.DELETE -> "DELETE";
            case AuditAction.LOGIN -> "LOGIN";
            default -> null;
        };
    }
}
