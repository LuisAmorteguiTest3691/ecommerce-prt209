package com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;

import java.util.List;

public interface InventoryMovementRepository extends BaseRepository<InventoryMovement, Long> {

    List<InventoryMovement> findByProductId(Integer productId);
}
