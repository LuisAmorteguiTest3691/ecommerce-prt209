package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryJpaRepository extends JpaRepository<CategoryJpaEntity, Integer> {

    Optional<CategoryJpaEntity> findByCode(String code);

    boolean existsByCode(String code);
}
