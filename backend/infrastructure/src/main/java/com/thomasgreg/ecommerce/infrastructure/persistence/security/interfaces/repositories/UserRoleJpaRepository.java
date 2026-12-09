package com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleJpaRepository extends JpaRepository<UserRoleJpaEntity, UserRoleId> {
}
