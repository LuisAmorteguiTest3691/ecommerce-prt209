package com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "AuditLogs", schema = "AUDIT",
        check = {
                @CheckConstraint(name = "CK_AuditLogs_OldValues", constraint = "OldValues IS NULL OR ISJSON(OldValues) = 1"),
                @CheckConstraint(name = "CK_AuditLogs_NewValues", constraint = "NewValues IS NULL OR ISJSON(NewValues) = 1")})
public class AuditLogJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserId",
            foreignKey = @ForeignKey(name = "FK_AuditLogs_Users"))
    private UserJpaEntity user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AuditActionId", nullable = false, columnDefinition = "tinyint",
            foreignKey = @ForeignKey(name = "FK_AuditLogs_AuditActions"))
    private AuditActionJpaEntity auditAction;

    @Column(name = "EntityName", length = 100, nullable = false)
    private String entityName;

    @Column(name = "EntityId", length = 50, nullable = false)
    private String entityId;

    @Lob
    @Column(name = "OldValues")
    private String oldValues;

    @Lob
    @Column(name = "NewValues")
    private String newValues;

    @Column(name = "IpAddress", length = 45)
    private String ipAddress;

    @Column(name = "OccurredAt", nullable = false)
    private LocalDateTime occurredAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserJpaEntity getUser() {
        return user;
    }

    public void setUser(UserJpaEntity user) {
        this.user = user;
    }

    public AuditActionJpaEntity getAuditAction() {
        return auditAction;
    }

    public void setAuditAction(AuditActionJpaEntity auditAction) {
        this.auditAction = auditAction;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getOldValues() {
        return oldValues;
    }

    public void setOldValues(String oldValues) {
        this.oldValues = oldValues;
    }

    public String getNewValues() {
        return newValues;
    }

    public void setNewValues(String newValues) {
        this.newValues = newValues;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}
