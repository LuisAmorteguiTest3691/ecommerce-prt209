package com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends BaseRepository<Inventory, Integer> {

    Optional<Inventory> findByProductId(Integer productId);

    List<Inventory> findLowStock();
}
