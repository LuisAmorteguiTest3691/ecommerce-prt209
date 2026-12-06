package com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.RoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleJpaRepository extends JpaRepository<RoleJpaEntity, Integer> {

    Optional<RoleJpaEntity> findByCode(String code);
}
