package com.thomasgreg.ecommerce.domain.repositories.inventory;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.inventory.InventoryMovement;

import java.util.List;

public interface InventoryMovementRepository extends BaseRepository<InventoryMovement, Long> {

    List<InventoryMovement> findByProductId(Integer productId);
}