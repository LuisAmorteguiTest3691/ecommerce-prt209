package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.repositories;

import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories.InventoryJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers.InventoryMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.specifications.InventorySpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InventoryRepositoryImpl extends BaseRepositoryImpl<Inventory, InventoryJpaEntity, Integer>
        implements InventoryRepository {

    private final InventoryJpaRepository inventoryJpaRepository;

    public InventoryRepositoryImpl(InventoryJpaRepository inventoryJpaRepository, InventoryMapper mapper) {
        super(inventoryJpaRepository, mapper);
        this.inventoryJpaRepository = inventoryJpaRepository;
    }

    @Override
    public Optional<Inventory> findByProductId(Integer productId) {
        return inventoryJpaRepository.findByProduct_Id(productId).map(mapper::toDomain);
    }

    @Override
    public List<Inventory> findLowStock() {
        Sort lowestFirst = Sort.sort(InventoryJpaEntity.class).by(InventoryJpaEntity::getQuantity).ascending();
        return toDomainList(inventoryJpaRepository.findAll(InventorySpecifications.lowStock(), lowestFirst));
    }
}
