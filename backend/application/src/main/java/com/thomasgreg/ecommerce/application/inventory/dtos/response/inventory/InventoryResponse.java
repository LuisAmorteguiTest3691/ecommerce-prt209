package com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory;

import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;

public record InventoryResponse(
        Integer productId,
        int quantity,
        int minStock,
        boolean lowStock
) {

    public static InventoryResponse from(Inventory inventory) {
        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getQuantity(),
                inventory.getMinStock(),
                inventory.isLowStock());
    }
}