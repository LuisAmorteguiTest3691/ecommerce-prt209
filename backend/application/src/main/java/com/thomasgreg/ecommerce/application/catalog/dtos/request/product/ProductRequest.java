package com.thomasgreg.ecommerce.application.catalog.dtos.request.product;

import java.math.BigDecimal;

public record ProductRequest(String sku, Integer categoryId, String name, String description, BigDecimal price) {
}