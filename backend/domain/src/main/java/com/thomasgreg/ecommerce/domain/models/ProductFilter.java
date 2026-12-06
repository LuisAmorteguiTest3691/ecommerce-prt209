package com.thomasgreg.ecommerce.domain.models;

import java.math.BigDecimal;

public record ProductFilter(
        String name,
        String sku,
        Integer categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean active
) {
}