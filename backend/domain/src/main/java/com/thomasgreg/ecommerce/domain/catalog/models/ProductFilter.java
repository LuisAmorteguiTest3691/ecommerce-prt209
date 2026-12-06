package com.thomasgreg.ecommerce.domain.catalog.models;

import java.math.BigDecimal;

/**
 * Criterios de búsqueda de productos. Los campos en null no se filtran.
 */
public record ProductFilter(
        String name,
        String sku,
        Integer categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean active
) {
}
