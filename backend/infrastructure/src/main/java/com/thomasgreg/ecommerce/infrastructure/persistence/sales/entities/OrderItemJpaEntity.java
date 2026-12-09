package com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "OrderItems", schema = "SALES",
        uniqueConstraints = @UniqueConstraint(name = "UQ_OrderItems_Order_Product", columnNames = {"OrderId", "ProductId"}),
        indexes = @Index(name = "IX_OrderItems_ProductId_Quantity", columnList = "ProductId, Quantity"),
        check = {
                @CheckConstraint(name = "CK_OrderItems_Quantity", constraint = "Quantity > 0"),
                @CheckConstraint(name = "CK_OrderItems_UnitPrice", constraint = "UnitPrice >= 0")})
public class OrderItemJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "OrderId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_OrderItems_Orders"))
    private OrderJpaEntity order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ProductId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_OrderItems_Products"))
    private ProductJpaEntity product;

    @Column(name = "Quantity", nullable = false)
    private int quantity;

    @Column(name = "UnitPrice", precision = 18, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "LineTotal", precision = 18, scale = 2, nullable = false)
    private BigDecimal lineTotal;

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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
}
