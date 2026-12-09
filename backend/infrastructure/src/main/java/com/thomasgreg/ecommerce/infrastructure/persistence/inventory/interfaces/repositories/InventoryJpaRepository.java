package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryJpaRepository extends JpaRepository<InventoryJpaEntity, Integer> {
}
