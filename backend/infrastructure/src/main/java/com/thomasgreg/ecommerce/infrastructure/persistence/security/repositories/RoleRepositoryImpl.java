package com.thomasgreg.ecommerce.infrastructure.persistence.security.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.QRoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.RoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.RoleJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers.RoleMapper;

import java.util.Optional;

public class RoleRepositoryImpl extends BaseRepositoryImpl<Role, RoleJpaEntity, Integer> implements RoleRepository {

    private static final QRoleJpaEntity role = QRoleJpaEntity.roleJpaEntity;

    public RoleRepositoryImpl(RoleJpaRepository roleJpaRepository, RoleMapper mapper, JPAQueryFactory queryFactory) {
        super(roleJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<Role> findByCode(String code) {
        return toDomainOptional(queryFactory
                .selectFrom(role)
                .where(role.code.eq(code))
                .fetchOne());
    }
}
