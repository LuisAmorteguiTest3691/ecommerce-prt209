package com.thomasgreg.ecommerce.infrastructure.persistence.audit.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.AuditLogJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AuditLogJpaRepository extends JpaRepository<AuditLogJpaEntity, Long>,
        JpaSpecificationExecutor<AuditLogJpaEntity> {
}
