package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryMovementJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.QInventoryMovementJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories.InventoryMovementJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers.InventoryMovementMapper;

import java.util.List;

public class InventoryMovementRepositoryImpl
        extends BaseRepositoryImpl<InventoryMovement, InventoryMovementJpaEntity, Long>
        implements InventoryMovementRepository {

    private static final QInventoryMovementJpaEntity movement = QInventoryMovementJpaEntity.inventoryMovementJpaEntity;

    public InventoryMovementRepositoryImpl(InventoryMovementJpaRepository inventoryMovementJpaRepository,
                                           InventoryMovementMapper mapper, JPAQueryFactory queryFactory) {
        super(inventoryMovementJpaRepository, mapper, queryFactory);
    }

    @Override
    public List<InventoryMovement> findByProductId(Integer productId) {
        return toDomainList(queryFactory
                .selectFrom(movement)
                .where(movement.product.id.eq(productId))
                .orderBy(movement.occurredAt.desc())
                .fetch());
    }
}
