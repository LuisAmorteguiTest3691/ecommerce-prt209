package com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.RoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleJpaRepository extends JpaRepository<RoleJpaEntity, Integer> {
}
