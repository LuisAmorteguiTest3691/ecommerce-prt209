package com.thomasgreg.ecommerce.infrastructure.persistence.audit.mappers;

import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.AuditActionJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.AuditLogJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class AuditLogMapper {

    private final EntityManager entityManager;

    public AuditLogMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public AuditLog toDomain(AuditLogJpaEntity entity) {
        AuditLog auditLog = new AuditLog(
                entity.getUser() == null ? null : entity.getUser().getId(),
                entity.getAuditAction().getId(),
                entity.getEntityName(),
                entity.getEntityId(),
                entity.getOldValues(),
                entity.getNewValues(),
                entity.getIpAddress(),
                entity.getOccurredAt());
        auditLog.setId(entity.getId());
        return auditLog;
    }

    public AuditLogJpaEntity toEntity(AuditLog domain) {
        AuditLogJpaEntity entity = new AuditLogJpaEntity();
        entity.setUser(domain.getUserId() == null ? null
                : entityManager.getReference(UserJpaEntity.class, domain.getUserId()));
        entity.setAuditAction(entityManager.getReference(AuditActionJpaEntity.class, domain.getAuditActionId()));
        entity.setEntityName(domain.getEntityName());
        entity.setEntityId(domain.getEntityId());
        entity.setOldValues(domain.getOldValues());
        entity.setNewValues(domain.getNewValues());
        entity.setIpAddress(domain.getIpAddress());
        entity.setOccurredAt(domain.getOccurredAt());
        return entity;
    }
}