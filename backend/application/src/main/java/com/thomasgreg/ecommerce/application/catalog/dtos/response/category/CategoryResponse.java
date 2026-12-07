package com.thomasgreg.ecommerce.application.catalog.dtos.response.category;

import com.thomasgreg.ecommerce.domain.catalog.entities.Category;

public record CategoryResponse(
        Integer id,
        String code,
        String name,
        String description,
        boolean active
) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getDescription(),
                category.isActive());
    }
}