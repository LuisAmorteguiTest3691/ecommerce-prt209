package com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers;

import com.thomasgreg.ecommerce.domain.master.entities.SystemParameter;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.SystemParameterJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class SystemParameterMapper implements EntityMapper<SystemParameter, SystemParameterJpaEntity> {

    @Override
    public SystemParameter toDomain(SystemParameterJpaEntity entity) {
        SystemParameter parameter = new SystemParameter();
        parameter.setId(entity.getId());
        parameter.setParamKey(entity.getParamKey());
        parameter.changeValue(entity.getParamValue());
        parameter.setDescription(entity.getDescription());
        if (!entity.isActive()) {
            parameter.deactivate();
        }
        AuditableMapper.copyAudit(entity, parameter);
        return parameter;
    }

    @Override
    public SystemParameterJpaEntity toEntity(SystemParameter domain) {
        SystemParameterJpaEntity entity = new SystemParameterJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(SystemParameter domain, SystemParameterJpaEntity entity) {
        entity.setParamKey(domain.getParamKey());
        entity.setParamValue(domain.getParamValue());
        entity.setDescription(domain.getDescription());
        entity.setActive(domain.isActive());
    }
}