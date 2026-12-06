package com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers;

import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.DocumentTypeJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class DocumentTypeMapper implements EntityMapper<DocumentType, DocumentTypeJpaEntity> {

    @Override
    public DocumentType toDomain(DocumentTypeJpaEntity entity) {
        DocumentType documentType = new DocumentType();
        documentType.setId(entity.getId());
        documentType.setCode(entity.getCode());
        documentType.setName(entity.getName());
        if (!entity.isActive()) {
            documentType.deactivate();
        }
        AuditableMapper.copyAudit(entity, documentType);
        return documentType;
    }

    @Override
    public DocumentTypeJpaEntity toEntity(DocumentType domain) {
        DocumentTypeJpaEntity entity = new DocumentTypeJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(DocumentType domain, DocumentTypeJpaEntity entity) {
        entity.setCode(domain.getCode());
        entity.setName(domain.getName());
        entity.setActive(domain.isActive());
    }
}