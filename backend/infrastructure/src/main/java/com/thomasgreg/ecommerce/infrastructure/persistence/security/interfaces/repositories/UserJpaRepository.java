package com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Integer> {

    Optional<UserJpaEntity> findByUserName(String userName);

    Optional<UserJpaEntity> findByEmail(String email);

    boolean existsByUserName(String userName);

    boolean existsByEmail(String email);
}
