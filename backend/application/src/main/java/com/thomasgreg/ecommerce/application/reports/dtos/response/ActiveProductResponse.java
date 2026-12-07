package com.thomasgreg.ecommerce.application.reports.dtos.response;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;

import java.math.BigDecimal;

public record ActiveProductResponse(
        Integer id,
        String sku,
        String name,
        Integer categoryId,
        BigDecimal price,
        int stock
) {

    public static ActiveProductResponse from(Product product, int stock) {
        return new ActiveProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCategoryId(),
                product.getPrice(),
                stock);
    }
}
