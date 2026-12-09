package com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.SystemParameterJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemParameterJpaRepository extends JpaRepository<SystemParameterJpaEntity, Integer> {
}
