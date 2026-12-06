package com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;

public final class AuditableMapper {

    private AuditableMapper() {
    }

    public static void copyAudit(AuditableJpaEntity source, AuditableEntity<?> target) {
        target.setCreatedAt(source.getCreatedAt());
        target.setCreatedBy(source.getCreatedBy());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setUpdatedBy(source.getUpdatedBy());
    }
}
