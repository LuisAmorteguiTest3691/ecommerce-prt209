package com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers;

import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.RoleJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper implements EntityMapper<Role, RoleJpaEntity> {

    @Override
    public Role toDomain(RoleJpaEntity entity) {
        Role role = new Role();
        role.setId(entity.getId());
        role.setCode(entity.getCode());
        role.setName(entity.getName());
        role.setDescription(entity.getDescription());
        if (!entity.isActive()) {
            role.deactivate();
        }
        AuditableMapper.copyAudit(entity, role);
        return role;
    }

    @Override
    public RoleJpaEntity toEntity(Role domain) {
        RoleJpaEntity entity = new RoleJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(Role domain, RoleJpaEntity entity) {
        entity.setCode(domain.getCode());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setActive(domain.isActive());
    }
}
