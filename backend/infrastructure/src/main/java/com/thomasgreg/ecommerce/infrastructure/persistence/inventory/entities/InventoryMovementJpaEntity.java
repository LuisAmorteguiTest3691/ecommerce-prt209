package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

@Entity
@Table(name = "InventoryMovements", schema = "INVENTORY")
@Check(name = "CK_InventoryMovements_Quantity", constraints = "Quantity > 0")
public class InventoryMovementJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OrderId",
            foreignKey = @ForeignKey(name = "FK_InventoryMovements_Orders"))
    private OrderJpaEntity order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ProductId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_InventoryMovements_Products"))
    private ProductJpaEntity product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MovementTypeId", nullable = false, columnDefinition = "tinyint",
            foreignKey = @ForeignKey(name = "FK_InventoryMovements_MovementTypes"))
    private MovementTypeJpaEntity movementType;

    @Column(name = "Quantity", nullable = false)
    private int quantity;

    @Column(name = "Reason", length = 250)
    private String reason;

    @Column(name = "OccurredAt", nullable = false)
    private LocalDateTime occurredAt;

    @Column(name = "CreatedBy", length = 50, nullable = false)
    private String createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OrderJpaEntity getOrder() {
        return order;
    }

    public void setOrder(OrderJpaEntity order) {
        this.order = order;
    }

    public ProductJpaEntity getProduct() {
        return product;
    }

    public void setProduct(ProductJpaEntity product) {
        this.product = product;
    }

    public MovementTypeJpaEntity getMovementType() {
        return movementType;
    }

    public void setMovementType(MovementTypeJpaEntity movementType) {
        this.movementType = movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}
