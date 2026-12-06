package com.thomasgreg.ecommerce.domain.inventory.entities;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;

import java.time.LocalDateTime;

/**
 * Movimiento de inventario. Historial inmutable: los errores se corrigen con un ajuste.
 */
public class InventoryMovement extends EntityBase<Long> {

    private final Long orderId;
    private final Integer productId;
    private final Short movementTypeId;
    private final int quantity;
    private final String reason;
    private final LocalDateTime occurredAt;
    private final String createdBy;

    // ---------- Navegación ----------
    private Order order;
    private Product product;
    private MovementType movementType;

    public InventoryMovement(Long orderId, Integer productId, Short movementTypeId,
                             int quantity, String reason, LocalDateTime occurredAt,
                             String createdBy) {
        if (productId == null || movementTypeId == null) {
            throw new BusinessException("El producto y el tipo de movimiento son obligatorios");
        }
        if (quantity <= 0) {
            throw new BusinessException("La cantidad del movimiento debe ser mayor a cero");
        }
        this.orderId = orderId;
        this.productId = productId;
        this.movementTypeId = movementTypeId;
        this.quantity = quantity;
        this.reason = reason;
        this.occurredAt = occurredAt;
        this.createdBy = createdBy;
    }

    public int getSignedQuantity() {
        return quantity * MovementType.signOf(movementTypeId);
    }

    public Long getOrderId() {
        return orderId;
    }

    public Integer getProductId() {
        return productId;
    }

    public Short getMovementTypeId() {
        return movementTypeId;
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

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public MovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(MovementType movementType) {
        this.movementType = movementType;
    }
}
