package com.thomasgreg.ecommerce.application.catalog.dtos.request.product;

import java.math.BigDecimal;

public record ProductSearchRequest(
        String name,
        String sku,
        Integer categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean active,
        Integer page,
        Integer size
) {
}