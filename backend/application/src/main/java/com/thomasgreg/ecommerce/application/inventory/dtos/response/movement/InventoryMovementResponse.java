package com.thomasgreg.ecommerce.application.inventory.dtos.response.movement;

import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;

import java.time.LocalDateTime;

public record InventoryMovementResponse(
        Long id,
        Long orderId,
        Integer productId,
        Short movementTypeId,
        int quantity,
        String reason,
        LocalDateTime occurredAt,
        String createdBy
) {

    public static InventoryMovementResponse from(InventoryMovement movement) {
        return new InventoryMovementResponse(
                movement.getId(),
                movement.getOrderId(),
                movement.getProductId(),
                movement.getMovementTypeId(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getOccurredAt(),
                movement.getCreatedBy());
    }
}