package com.thomasgreg.ecommerce.domain.repositories.inventory;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.inventory.Inventory;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends BaseRepository<Inventory, Integer> {

    Optional<Inventory> findByProductId(Integer productId);

    List<Inventory> findLowStock();
}