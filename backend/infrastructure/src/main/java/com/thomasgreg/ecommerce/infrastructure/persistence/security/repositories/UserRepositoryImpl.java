package com.thomasgreg.ecommerce.infrastructure.persistence.security.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.entities.UserRole;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.QRoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.QUserJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.QUserRoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.UserJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.UserRoleJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers.UserMapper;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class UserRepositoryImpl extends BaseRepositoryImpl<User, UserJpaEntity, Integer> implements UserRepository {

    private static final QUserJpaEntity user = QUserJpaEntity.userJpaEntity;
    private static final QUserRoleJpaEntity userRole = QUserRoleJpaEntity.userRoleJpaEntity;
    private static final QRoleJpaEntity role = QRoleJpaEntity.roleJpaEntity;

    private final UserJpaRepository userJpaRepository;
    private final UserRoleJpaRepository userRoleJpaRepository;
    private final UserMapper userMapper;

    public UserRepositoryImpl(UserJpaRepository userJpaRepository, UserRoleJpaRepository userRoleJpaRepository,
                              UserMapper userMapper, JPAQueryFactory queryFactory) {
        super(userJpaRepository, userMapper, queryFactory);
        this.userJpaRepository = userJpaRepository;
        this.userRoleJpaRepository = userRoleJpaRepository;
        this.userMapper = userMapper;
    }

    @Override
    public Optional<User> getById(Integer id) {
        return userJpaRepository.findById(id).map(this::toDomainWithRoles);
    }

    @Override
    public List<User> getAll() {
        return queryFactory
                .selectFrom(user)
                .orderBy(user.userName.asc())
                .fetch()
                .stream()
                .map(this::toDomainWithRoles)
                .toList();
    }

    @Override
    public Optional<User> findByUserName(String userName) {
        return Optional.ofNullable(queryFactory
                        .selectFrom(user)
                        .where(user.userName.eq(userName))
                        .fetchOne())
                .map(this::toDomainWithRoles);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(queryFactory
                        .selectFrom(user)
                        .where(user.email.eq(email))
                        .fetchOne())
                .map(this::toDomainWithRoles);
    }

    @Override
    public boolean existsByUserName(String userName) {
        return queryFactory
                .selectOne()
                .from(user)
                .where(user.userName.eq(userName))
                .fetchFirst() != null;
    }

    @Override
    public boolean existsByEmail(String email) {
        return queryFactory
                .selectOne()
                .from(user)
                .where(user.email.eq(email))
                .fetchFirst() != null;
    }

    @Override
    @Transactional
    public User add(User newUser) {
        UserJpaEntity saved = userJpaRepository.save(userMapper.toEntity(newUser));
        syncUserRoles(newUser, saved);
        return toDomainWithRoles(saved);
    }

    @Override
    @Transactional
    public void addRange(List<User> users) {
        users.forEach(this::add);
    }

    @Override
    @Transactional
    public void update(User changedUser) {
        UserJpaEntity entity = findExisting(changedUser.getId());
        userMapper.updateEntity(changedUser, entity);
        syncUserRoles(changedUser, entity);
    }

    @Override
    @Transactional
    public void delete(User existingUser) {
        userRoleJpaRepository.deleteAll(findUserRoles(existingUser.getId()));
        super.delete(existingUser);
    }

    private List<UserRoleJpaEntity> findUserRoles(Integer userId) {
        return queryFactory
                .selectFrom(userRole)
                .innerJoin(userRole.role, role).fetchJoin()
                .where(userRole.user.id.eq(userId))
                .fetch();
    }

    private User toDomainWithRoles(UserJpaEntity entity) {
        return userMapper.toDomain(entity, findUserRoles(entity.getId()));
    }

    private void syncUserRoles(User source, UserJpaEntity entity) {
        List<UserRoleJpaEntity> current = findUserRoles(entity.getId());
        Set<Integer> desiredRoleIds = source.getUserRoles().stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toSet());
        Set<Integer> currentRoleIds = current.stream()
                .map(assigned -> assigned.getId().getRoleId())
                .collect(Collectors.toSet());

        userRoleJpaRepository.deleteAll(current.stream()
                .filter(assigned -> !desiredRoleIds.contains(assigned.getId().getRoleId()))
                .toList());
        userRoleJpaRepository.saveAll(source.getUserRoles().stream()
                .filter(desired -> !currentRoleIds.contains(desired.getRoleId()))
                .map(desired -> userMapper.toEntity(desired, entity))
                .toList());
    }
}
