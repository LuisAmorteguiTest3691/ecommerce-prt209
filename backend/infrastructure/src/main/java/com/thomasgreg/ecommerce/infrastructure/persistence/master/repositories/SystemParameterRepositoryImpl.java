package com.thomasgreg.ecommerce.infrastructure.persistence.master.repositories;

import com.thomasgreg.ecommerce.domain.master.entities.SystemParameter;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.SystemParameterRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.SystemParameterJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories.SystemParameterJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers.SystemParameterMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SystemParameterRepositoryImpl extends BaseRepositoryImpl<SystemParameter, SystemParameterJpaEntity, Integer>
        implements SystemParameterRepository {

    private final SystemParameterJpaRepository systemParameterJpaRepository;

    public SystemParameterRepositoryImpl(SystemParameterJpaRepository systemParameterJpaRepository,
                                         SystemParameterMapper mapper) {
        super(systemParameterJpaRepository, mapper);
        this.systemParameterJpaRepository = systemParameterJpaRepository;
    }

    @Override
    public Optional<SystemParameter> findByKey(String paramKey) {
        return systemParameterJpaRepository.findByParamKey(paramKey).map(mapper::toDomain);
    }
}