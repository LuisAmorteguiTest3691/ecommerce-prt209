package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.QInventoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories.InventoryJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers.InventoryMapper;

import java.util.List;
import java.util.Optional;

public class InventoryRepositoryImpl extends BaseRepositoryImpl<Inventory, InventoryJpaEntity, Integer>
        implements InventoryRepository {

    private static final QInventoryJpaEntity inventory = QInventoryJpaEntity.inventoryJpaEntity;

    public InventoryRepositoryImpl(InventoryJpaRepository inventoryJpaRepository, InventoryMapper mapper,
                                   JPAQueryFactory queryFactory) {
        super(inventoryJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<Inventory> findByProductId(Integer productId) {
        return toDomainOptional(queryFactory
                .selectFrom(inventory)
                .where(inventory.product.id.eq(productId))
                .fetchOne());
    }

    @Override
    public List<Inventory> findLowStock() {
        return toDomainList(queryFactory
                .selectFrom(inventory)
                .where(inventory.quantity.loe(inventory.minStock))
                .orderBy(inventory.quantity.asc())
                .fetch());
    }
}
