package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, Integer>,
        JpaSpecificationExecutor<ProductJpaEntity> {

    Optional<ProductJpaEntity> findBySku(String sku);

    boolean existsBySku(String sku);

    List<ProductJpaEntity> findByActiveTrueOrderByNameAsc();
}
