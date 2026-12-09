package com.thomasgreg.ecommerce.infrastructure.persistence.master.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.DocumentTypeRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.DocumentTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.QDocumentTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories.DocumentTypeJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers.DocumentTypeMapper;

import java.util.Optional;

public class DocumentTypeRepositoryImpl extends BaseRepositoryImpl<DocumentType, DocumentTypeJpaEntity, Integer>
        implements DocumentTypeRepository {

    private static final QDocumentTypeJpaEntity documentType = QDocumentTypeJpaEntity.documentTypeJpaEntity;

    public DocumentTypeRepositoryImpl(DocumentTypeJpaRepository documentTypeJpaRepository, DocumentTypeMapper mapper,
                                      JPAQueryFactory queryFactory) {
        super(documentTypeJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<DocumentType> findByCode(String code) {
        return toDomainOptional(queryFactory
                .selectFrom(documentType)
                .where(documentType.code.eq(code))
                .fetchOne());
    }
}
