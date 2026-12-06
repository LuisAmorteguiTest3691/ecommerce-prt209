package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers;

import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper implements EntityMapper<Inventory, InventoryJpaEntity> {

    private final EntityManager entityManager;

    public InventoryMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Inventory toDomain(InventoryJpaEntity entity) {
        Inventory inventory = new Inventory();
        inventory.setId(entity.getId());
        inventory.setProductId(entity.getProduct().getId());
        inventory.adjust(entity.getQuantity());
        inventory.setMinStock(entity.getMinStock());
        AuditableMapper.copyAudit(entity, inventory);
        return inventory;
    }

    @Override
    public InventoryJpaEntity toEntity(Inventory domain) {
        InventoryJpaEntity entity = new InventoryJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(Inventory domain, InventoryJpaEntity entity) {
        entity.setProduct(entityManager.getReference(ProductJpaEntity.class, domain.getProductId()));
        entity.setQuantity(domain.getQuantity());
        entity.setMinStock(domain.getMinStock());
    }
}
