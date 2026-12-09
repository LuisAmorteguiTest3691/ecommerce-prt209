package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryMovementJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryMovementJpaRepository extends JpaRepository<InventoryMovementJpaEntity, Long> {
}
