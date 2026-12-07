package com.thomasgreg.ecommerce.application.sales.dtos.response.order;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderDiscount;

import java.math.BigDecimal;

public record OrderDiscountResponse(
        Short discountTypeId,
        String code,
        String name,
        BigDecimal percentage,
        BigDecimal amount
) {

    public static OrderDiscountResponse from(OrderDiscount discount, DiscountType discountType) {
        return new OrderDiscountResponse(
                discount.getDiscountTypeId(),
                discountType == null ? null : discountType.getCode(),
                discountType == null ? null : discountType.getName(),
                discount.getPercentage(),
                discount.getAmount());
    }
}
