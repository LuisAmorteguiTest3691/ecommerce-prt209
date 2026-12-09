package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, Integer> {
}
