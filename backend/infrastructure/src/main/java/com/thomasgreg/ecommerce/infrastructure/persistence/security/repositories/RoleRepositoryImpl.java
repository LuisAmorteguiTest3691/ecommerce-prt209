package com.thomasgreg.ecommerce.infrastructure.persistence.security.repositories;

import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.RoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.RoleJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers.RoleMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RoleRepositoryImpl extends BaseRepositoryImpl<Role, RoleJpaEntity, Integer> implements RoleRepository {

    private final RoleJpaRepository roleJpaRepository;

    public RoleRepositoryImpl(RoleJpaRepository roleJpaRepository, RoleMapper mapper) {
        super(roleJpaRepository, mapper);
        this.roleJpaRepository = roleJpaRepository;
    }

    @Override
    public Optional<Role> findByCode(String code) {
        return roleJpaRepository.findByCode(code).map(mapper::toDomain);
    }
}
