package com.thomasgreg.ecommerce.infrastructure.persistence.master.repositories;

import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.DocumentTypeRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.DocumentTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories.DocumentTypeJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers.DocumentTypeMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DocumentTypeRepositoryImpl extends BaseRepositoryImpl<DocumentType, DocumentTypeJpaEntity, Integer>
        implements DocumentTypeRepository {

    private final DocumentTypeJpaRepository documentTypeJpaRepository;

    public DocumentTypeRepositoryImpl(DocumentTypeJpaRepository documentTypeJpaRepository, DocumentTypeMapper mapper) {
        super(documentTypeJpaRepository, mapper);
        this.documentTypeJpaRepository = documentTypeJpaRepository;
    }

    @Override
    public Optional<DocumentType> findByCode(String code) {
        return documentTypeJpaRepository.findByCode(code).map(mapper::toDomain);
    }
}