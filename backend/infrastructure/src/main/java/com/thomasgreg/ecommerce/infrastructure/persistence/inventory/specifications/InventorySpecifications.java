package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.specifications;

import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities.InventoryJpaEntity_;
import org.springframework.data.jpa.domain.Specification;

public final class InventorySpecifications {

    private InventorySpecifications() {
    }

    public static Specification<InventoryJpaEntity> lowStock() {
        return (root, query, builder) -> builder.lessThanOrEqualTo(
                root.get(InventoryJpaEntity_.quantity), root.get(InventoryJpaEntity_.minStock));
    }
}
