package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.repositories;

import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryMovementJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories.InventoryMovementJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers.InventoryMovementMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InventoryMovementRepositoryImpl
        extends BaseRepositoryImpl<InventoryMovement, InventoryMovementJpaEntity, Long>
        implements InventoryMovementRepository {

    private final InventoryMovementJpaRepository inventoryMovementJpaRepository;

    public InventoryMovementRepositoryImpl(InventoryMovementJpaRepository inventoryMovementJpaRepository,
                                           InventoryMovementMapper mapper) {
        super(inventoryMovementJpaRepository, mapper);
        this.inventoryMovementJpaRepository = inventoryMovementJpaRepository;
    }

    @Override
    public List<InventoryMovement> findByProductId(Integer productId) {
        return toDomainList(inventoryMovementJpaRepository.findByProduct_IdOrderByOccurredAtDesc(productId));
    }
}
