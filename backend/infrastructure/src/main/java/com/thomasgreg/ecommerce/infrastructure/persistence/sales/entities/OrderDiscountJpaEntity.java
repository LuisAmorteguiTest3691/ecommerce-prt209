package com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountTypeJpaEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "OrderDiscounts", schema = "SALES",
        uniqueConstraints = @UniqueConstraint(name = "UQ_OrderDiscounts_Order_DiscountType", columnNames = {"OrderId", "DiscountTypeId"}))
public class OrderDiscountJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "DiscountTypeId", nullable = false, columnDefinition = "tinyint",
            foreignKey = @ForeignKey(name = "FK_OrderDiscounts_DiscountTypes"))
    private DiscountTypeJpaEntity discountType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "OrderId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_OrderDiscounts_Orders"))
    private OrderJpaEntity order;

    @Column(name = "Percentage", precision = 5, scale = 2, nullable = false)
    private BigDecimal percentage;

    @Column(name = "Amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal amount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DiscountTypeJpaEntity getDiscountType() {
        return discountType;
    }

    public void setDiscountType(DiscountTypeJpaEntity discountType) {
        this.discountType = discountType;
    }

    public OrderJpaEntity getOrder() {
        return order;
    }

    public void setOrder(OrderJpaEntity order) {
        this.order = order;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
