package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface InventoryJpaRepository extends JpaRepository<InventoryJpaEntity, Integer>,
        JpaSpecificationExecutor<InventoryJpaEntity> {

    Optional<InventoryJpaEntity> findByProduct_Id(Integer productId);
}
