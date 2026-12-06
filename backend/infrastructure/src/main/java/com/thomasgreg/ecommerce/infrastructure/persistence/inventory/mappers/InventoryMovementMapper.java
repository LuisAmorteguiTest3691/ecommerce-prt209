package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers;

import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryMovementJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.MovementTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class InventoryMovementMapper implements EntityMapper<InventoryMovement, InventoryMovementJpaEntity> {

    private final EntityManager entityManager;

    public InventoryMovementMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public InventoryMovement toDomain(InventoryMovementJpaEntity entity) {
        InventoryMovement movement = new InventoryMovement(
                entity.getOrder() == null ? null : entity.getOrder().getId(),
                entity.getProduct().getId(),
                entity.getMovementType().getId(),
                entity.getQuantity(),
                entity.getReason(),
                entity.getOccurredAt(),
                entity.getCreatedBy());
        movement.setId(entity.getId());
        return movement;
    }

    @Override
    public InventoryMovementJpaEntity toEntity(InventoryMovement domain) {
        InventoryMovementJpaEntity entity = new InventoryMovementJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(InventoryMovement domain, InventoryMovementJpaEntity entity) {
        entity.setOrder(domain.getOrderId() == null ? null
                : entityManager.getReference(OrderJpaEntity.class, domain.getOrderId()));
        entity.setProduct(entityManager.getReference(ProductJpaEntity.class, domain.getProductId()));
        entity.setMovementType(entityManager.getReference(MovementTypeJpaEntity.class, domain.getMovementTypeId()));
        entity.setQuantity(domain.getQuantity());
        entity.setReason(domain.getReason());
        entity.setOccurredAt(domain.getOccurredAt());
        entity.setCreatedBy(domain.getCreatedBy());
    }
}
