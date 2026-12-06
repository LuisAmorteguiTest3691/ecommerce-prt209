package com.thomasgreg.ecommerce.domain.entities.audit;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.enums.audit.AuditAction;

import java.time.LocalDateTime;

public class AuditLog extends EntityBase<Long> {

    private final Integer userId;
    private final AuditAction action;
    private final String entityName;
    private final String entityId;
    private final String oldValues;
    private final String newValues;
    private final String ipAddress;
    private final LocalDateTime occurredAt;

    public AuditLog(Integer userId, AuditAction action, String entityName, String entityId,
                    String oldValues, String newValues, String ipAddress,
                    LocalDateTime occurredAt) {
        if (action == null || entityName == null || entityId == null) {
            throw new BusinessException("La acción, la entidad y su id son obligatorios en la auditoría");
        }
        this.userId = userId;
        this.action = action;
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

    public AuditAction getAction() {
        return action;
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
}