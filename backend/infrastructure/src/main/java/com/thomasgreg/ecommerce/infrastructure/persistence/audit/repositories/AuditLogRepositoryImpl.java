package com.thomasgreg.ecommerce.infrastructure.persistence.audit.repositories;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;
import com.thomasgreg.ecommerce.domain.audit.interfaces.repositories.AuditLogRepository;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.AuditLogJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.QAuditLogJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.interfaces.repositories.AuditLogJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.mappers.AuditLogMapper;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional(readOnly = true)
public class AuditLogRepositoryImpl implements AuditLogRepository {

    private static final QAuditLogJpaEntity auditLog = QAuditLogJpaEntity.auditLogJpaEntity;

    private final AuditLogJpaRepository auditLogJpaRepository;
    private final AuditLogMapper mapper;
    private final JPAQueryFactory queryFactory;

    public AuditLogRepositoryImpl(AuditLogJpaRepository auditLogJpaRepository, AuditLogMapper mapper,
                                  JPAQueryFactory queryFactory) {
        this.auditLogJpaRepository = auditLogJpaRepository;
        this.mapper = mapper;
        this.queryFactory = queryFactory;
    }

    @Override
    @Transactional
    public AuditLog add(AuditLog newAuditLog) {
        return mapper.toDomain(auditLogJpaRepository.save(mapper.toEntity(newAuditLog)));
    }

    @Override
    public PagedResult<AuditLog> search(String entityName, Integer userId, int page, int size) {
        BooleanExpression[] conditions = {
                entityName == null || entityName.isBlank() ? null : auditLog.entityName.eq(entityName),
                userId == null ? null : auditLog.user.id.eq(userId)
        };

        List<AuditLogJpaEntity> rows = queryFactory
                .selectFrom(auditLog)
                .where(conditions)
                .orderBy(auditLog.occurredAt.desc())
                .offset((long) page * size)
                .limit(size)
                .fetch();

        Long total = queryFactory
                .select(auditLog.count())
                .from(auditLog)
                .where(conditions)
                .fetchOne();

        return new PagedResult<>(rows.stream().map(mapper::toDomain).toList(), page, size, total == null ? 0 : total);
    }
}
