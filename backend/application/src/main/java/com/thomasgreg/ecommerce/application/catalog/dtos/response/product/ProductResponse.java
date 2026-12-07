package com.thomasgreg.ecommerce.application.catalog.dtos.response.product;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Integer id,
        String sku,
        Integer categoryId,
        String name,
        String description,
        BigDecimal price,
        boolean active
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getCategoryId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.isActive());
    }
}