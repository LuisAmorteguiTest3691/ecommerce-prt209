package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;

import java.math.BigDecimal;

/**
 * Descuento aplicado a una orden. Sus datos son inmutables.
 */
public class OrderDiscount extends EntityBase<Long> {

    private Long orderId;
    private final Short discountTypeId;
    private final BigDecimal percentage;
    private final BigDecimal amount;

    // ---------- Navegación ----------
    private Order order;
    private DiscountType discountType;

    public OrderDiscount(Short discountTypeId, BigDecimal percentage, BigDecimal amount) {
        this.discountTypeId = discountTypeId;
        this.percentage = percentage;
        this.amount = amount;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Short getDiscountTypeId() {
        return discountTypeId;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
        this.orderId = order != null ? order.getId() : null;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }
}
