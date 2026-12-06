package com.thomasgreg.ecommerce.domain.models;

import java.math.BigDecimal;

public record TopSellingProduct(
        Integer productId,
        String sku,
        String name,
        long totalQuantity,
        BigDecimal totalAmount
) {
}