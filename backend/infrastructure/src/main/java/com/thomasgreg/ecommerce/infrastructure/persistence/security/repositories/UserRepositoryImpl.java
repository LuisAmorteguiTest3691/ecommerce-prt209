package com.thomasgreg.ecommerce.infrastructure.persistence.security.repositories;

import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.entities.UserRole;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.UserJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.UserRoleJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers.UserMapper;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class UserRepositoryImpl extends BaseRepositoryImpl<User, UserJpaEntity, Integer> implements UserRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserRoleJpaRepository userRoleJpaRepository;
    private final UserMapper userMapper;

    public UserRepositoryImpl(UserJpaRepository userJpaRepository, UserRoleJpaRepository userRoleJpaRepository,
                              UserMapper userMapper) {
        super(userJpaRepository, userMapper);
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
        return userJpaRepository.findAll(Sort.sort(UserJpaEntity.class).by(UserJpaEntity::getUserName).ascending())
                .stream()
                .map(this::toDomainWithRoles)
                .toList();
    }

    @Override
    public Optional<User> findByUserName(String userName) {
        return userJpaRepository.findByUserName(userName).map(this::toDomainWithRoles);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpaRepository.findByEmail(email).map(this::toDomainWithRoles);
    }

    @Override
    public boolean existsByUserName(String userName) {
        return userJpaRepository.existsByUserName(userName);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public User add(User user) {
        UserJpaEntity saved = userJpaRepository.save(userMapper.toEntity(user));
        syncUserRoles(user, saved);
        return toDomainWithRoles(saved);
    }

    @Override
    @Transactional
    public void addRange(List<User> users) {
        users.forEach(this::add);
    }

    @Override
    @Transactional
    public void update(User user) {
        UserJpaEntity entity = findExisting(user.getId());
        userMapper.updateEntity(user, entity);
        syncUserRoles(user, entity);
    }

    @Override
    @Transactional
    public void delete(User user) {
        userRoleJpaRepository.deleteAll(userRoleJpaRepository.findByUser_Id(user.getId()));
        super.delete(user);
    }

    private User toDomainWithRoles(UserJpaEntity entity) {
        return userMapper.toDomain(entity, userRoleJpaRepository.findByUser_Id(entity.getId()));
    }

    private void syncUserRoles(User user, UserJpaEntity entity) {
        List<UserRoleJpaEntity> current = userRoleJpaRepository.findByUser_Id(entity.getId());
        Set<Integer> desiredRoleIds = user.getUserRoles().stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toSet());
        Set<Integer> currentRoleIds = current.stream()
                .map(userRole -> userRole.getId().getRoleId())
                .collect(Collectors.toSet());
        userRoleJpaRepository.deleteAll(current.stream()
                .filter(userRole -> !desiredRoleIds.contains(userRole.getId().getRoleId()))
                .toList());
        userRoleJpaRepository.saveAll(user.getUserRoles().stream()
                .filter(userRole -> !currentRoleIds.contains(userRole.getRoleId()))
                .map(userRole -> userMapper.toEntity(userRole, entity))
                .toList());
    }
}
