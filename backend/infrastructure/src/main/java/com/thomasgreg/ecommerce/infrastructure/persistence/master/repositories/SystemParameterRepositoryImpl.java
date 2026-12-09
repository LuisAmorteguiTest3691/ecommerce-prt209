package com.thomasgreg.ecommerce.infrastructure.persistence.master.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.master.entities.SystemParameter;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.SystemParameterRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.QSystemParameterJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.SystemParameterJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories.SystemParameterJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers.SystemParameterMapper;

import java.util.Optional;

public class SystemParameterRepositoryImpl extends BaseRepositoryImpl<SystemParameter, SystemParameterJpaEntity, Integer>
        implements SystemParameterRepository {

    private static final QSystemParameterJpaEntity parameter = QSystemParameterJpaEntity.systemParameterJpaEntity;

    public SystemParameterRepositoryImpl(SystemParameterJpaRepository systemParameterJpaRepository,
                                         SystemParameterMapper mapper, JPAQueryFactory queryFactory) {
        super(systemParameterJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<SystemParameter> findByKey(String paramKey) {
        return toDomainOptional(queryFactory
                .selectFrom(parameter)
                .where(parameter.paramKey.eq(paramKey))
                .fetchOne());
    }
}
