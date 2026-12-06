package com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.SystemParameterJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemParameterJpaRepository extends JpaRepository<SystemParameterJpaEntity, Integer> {

    Optional<SystemParameterJpaEntity> findByParamKey(String paramKey);
}