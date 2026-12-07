package com.thomasgreg.ecommerce.application.inventory.dtos.request.movement;

public record InventoryMovementRequest(Integer productId, Integer quantity, String reason) {
}