package com.thomasgreg.ecommerce.domain.entities.sales;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;

import java.math.BigDecimal;

public class OrderDiscount extends EntityBase<Long> {

    private final Short discountTypeId;
    private final BigDecimal percentage;
    private final BigDecimal amount;

    public OrderDiscount(Short discountTypeId, BigDecimal percentage, BigDecimal amount) {
        this.discountTypeId = discountTypeId;
        this.percentage = percentage;
        this.amount = amount;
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
}