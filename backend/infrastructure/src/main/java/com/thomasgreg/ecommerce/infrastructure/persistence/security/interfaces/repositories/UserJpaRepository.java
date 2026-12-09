package com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Integer> {
}
