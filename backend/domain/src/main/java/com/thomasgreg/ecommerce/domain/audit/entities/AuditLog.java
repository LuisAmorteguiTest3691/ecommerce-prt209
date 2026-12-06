package com.thomasgreg.ecommerce.domain.audit.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.security.entities.User;

import java.time.LocalDateTime;

/**
 * Registro inmutable de auditoría: sus datos no cambian después de crearse.
 */
public class AuditLog extends EntityBase<Long> {

    private final Integer userId;
    private final Short auditActionId;
    private final String entityName;
    private final String entityId;
    private final String oldValues;
    private final String newValues;
    private final String ipAddress;
    private final LocalDateTime occurredAt;

    // ---------- Navegación ----------
    private User user;
    private AuditAction auditAction;

    public AuditLog(Integer userId, Short auditActionId, String entityName, String entityId,
                    String oldValues, String newValues, String ipAddress,
                    LocalDateTime occurredAt) {
        if (auditActionId == null || entityName == null || entityId == null) {
            throw new BusinessException("La acción, la entidad y su id son obligatorios en la auditoría");
        }
        this.userId = userId;
        this.auditActionId = auditActionId;
        this.entityName = entityName;
        this.entityId = entityId;
        this.oldValues = oldValues;
        this.newValues = newValues;
        this.ipAddress = ipAddress;
        this.occurredAt = occurredAt;
    }

    public Integer getUserId() {
        return userId;
    }

    public Short getAuditActionId() {
        return auditActionId;
    }

    public String getEntityName() {
        return entityName;
    }

    public String getEntityId() {
        return entityId;
    }

    public String getOldValues() {
        return oldValues;
    }

    public String getNewValues() {
        return newValues;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public AuditAction getAuditAction() {
        return auditAction;
    }

    public void setAuditAction(AuditAction auditAction) {
        this.auditAction = auditAction;
    }
}
