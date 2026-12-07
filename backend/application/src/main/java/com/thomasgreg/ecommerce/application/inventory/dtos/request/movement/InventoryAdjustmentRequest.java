package com.thomasgreg.ecommerce.application.inventory.dtos.request.movement;

public record InventoryAdjustmentRequest(Integer productId, Integer newQuantity, String reason) {
}