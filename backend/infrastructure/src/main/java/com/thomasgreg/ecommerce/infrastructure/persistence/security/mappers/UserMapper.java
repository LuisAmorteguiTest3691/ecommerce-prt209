package com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers;

import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.entities.UserRole;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.RoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleId;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper implements EntityMapper<User, UserJpaEntity> {

    private final RoleMapper roleMapper;
    private final EntityManager entityManager;

    public UserMapper(RoleMapper roleMapper, EntityManager entityManager) {
        this.roleMapper = roleMapper;
        this.entityManager = entityManager;
    }

    @Override
    public User toDomain(UserJpaEntity entity) {
        User user = new User();
        user.setId(entity.getId());
        user.setUserName(entity.getUserName());
        user.setEmail(entity.getEmail());
        user.changePassword(entity.getPasswordHash());
        user.restoreLoginState(entity.getAccessFailedCount(), entity.getLockoutEndAt(), entity.getLastLoginAt());
        if (!entity.isActive()) {
            user.deactivate();
        }
        AuditableMapper.copyAudit(entity, user);
        return user;
    }

    public User toDomain(UserJpaEntity entity, List<UserRoleJpaEntity> userRoles) {
        User user = toDomain(entity);
        userRoles.forEach(userRole -> user.restoreUserRole(toDomain(userRole, user)));
        return user;
    }

    @Override
    public UserJpaEntity toEntity(User domain) {
        UserJpaEntity entity = new UserJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(User domain, UserJpaEntity entity) {
        entity.setUserName(domain.getUserName());
        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setAccessFailedCount(domain.getAccessFailedCount());
        entity.setLockoutEndAt(domain.getLockoutEndAt());
        entity.setLastLoginAt(domain.getLastLoginAt());
        entity.setActive(domain.isActive());
    }

    public UserRoleJpaEntity toEntity(UserRole domain, UserJpaEntity user) {
        UserRoleJpaEntity entity = new UserRoleJpaEntity();
        entity.setId(new UserRoleId(user.getId(), domain.getRoleId()));
        entity.setUser(user);
        entity.setRole(entityManager.getReference(RoleJpaEntity.class, domain.getRoleId()));
        entity.setAssignedAt(domain.getAssignedAt());
        entity.setAssignedBy(domain.getAssignedBy());
        return entity;
    }

    private UserRole toDomain(UserRoleJpaEntity entity, User user) {
        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(roleMapper.toDomain(entity.getRole()));
        userRole.setAssignedAt(entity.getAssignedAt());
        userRole.setAssignedBy(entity.getAssignedBy());
        return userRole;
    }
}
