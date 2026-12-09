package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryJpaRepository extends JpaRepository<CategoryJpaEntity, Integer> {
}
