package com.thomasgreg.ecommerce.domain.entities.inventory;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.enums.inventory.MovementType;

import java.time.LocalDateTime;

public class InventoryMovement extends EntityBase<Long> {

    private final Long orderId;
    private final Integer productId;
    private final MovementType movementType;
    private final int quantity;
    private final String reason;
    private final LocalDateTime occurredAt;
    private final String createdBy;

    public InventoryMovement(Long orderId, Integer productId, MovementType movementType,
                             int quantity, String reason, LocalDateTime occurredAt,
                             String createdBy) {
        if (productId == null || movementType == null) {
            throw new BusinessException("El producto y el tipo de movimiento son obligatorios");
        }
        if (quantity <= 0) {
            throw new BusinessException("La cantidad del movimiento debe ser mayor a cero");
        }
        this.orderId = orderId;
        this.productId = productId;
        this.movementType = movementType;
        this.quantity = quantity;
        this.reason = reason;
        this.occurredAt = occurredAt;
        this.createdBy = createdBy;
    }

    public int getSignedQuantity() {
        return quantity * movementType.getSign();
    }

    public Long getOrderId() {
        return orderId;
    }

    public Integer getProductId() {
        return productId;
    }

    public MovementType getMovementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}