package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryMovementJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryMovementJpaRepository extends JpaRepository<InventoryMovementJpaEntity, Long> {

    List<InventoryMovementJpaEntity> findByProduct_IdOrderByOccurredAtDesc(Integer productId);
}
