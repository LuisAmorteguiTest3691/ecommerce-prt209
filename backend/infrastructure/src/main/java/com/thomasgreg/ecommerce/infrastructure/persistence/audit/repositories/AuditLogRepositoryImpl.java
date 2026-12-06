package com.thomasgreg.ecommerce.infrastructure.persistence.audit.repositories;

import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;
import com.thomasgreg.ecommerce.domain.audit.interfaces.repositories.AuditLogRepository;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.AuditLogJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.interfaces.repositories.AuditLogJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.mappers.AuditLogMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.specifications.AuditLogSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class AuditLogRepositoryImpl implements AuditLogRepository {

    private final AuditLogJpaRepository auditLogJpaRepository;
    private final AuditLogMapper mapper;

    public AuditLogRepositoryImpl(AuditLogJpaRepository auditLogJpaRepository, AuditLogMapper mapper) {
        this.auditLogJpaRepository = auditLogJpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AuditLog add(AuditLog auditLog) {
        return mapper.toDomain(auditLogJpaRepository.save(mapper.toEntity(auditLog)));
    }

    @Override
    public PagedResult<AuditLog> search(String entityName, Integer userId, int page, int size) {
        Sort newestFirst = Sort.sort(AuditLogJpaEntity.class).by(AuditLogJpaEntity::getOccurredAt).descending();
        Page<AuditLogJpaEntity> result = auditLogJpaRepository.findAll(
                AuditLogSpecifications.search(entityName, userId),
                PageRequest.of(page, size, newestFirst));
        return new PagedResult<>(result.map(mapper::toDomain).getContent(), page, size, result.getTotalElements());
    }
}
