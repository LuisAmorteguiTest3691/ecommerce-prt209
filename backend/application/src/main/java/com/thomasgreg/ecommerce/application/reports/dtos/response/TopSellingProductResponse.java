package com.thomasgreg.ecommerce.application.reports.dtos.response;

import com.thomasgreg.ecommerce.domain.reports.models.TopSellingProduct;

import java.math.BigDecimal;

public record TopSellingProductResponse(
        Integer productId,
        String sku,
        String name,
        long totalQuantity,
        BigDecimal totalAmount
) {

    public static TopSellingProductResponse from(TopSellingProduct product) {
        return new TopSellingProductResponse(
                product.productId(),
                product.sku(),
                product.name(),
                product.totalQuantity(),
                product.totalAmount());
    }
}
