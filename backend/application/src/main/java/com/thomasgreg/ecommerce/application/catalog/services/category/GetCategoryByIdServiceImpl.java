package com.thomasgreg.ecommerce.application.catalog.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.GetCategoryByIdService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Optional;

public class GetCategoryByIdServiceImpl implements GetCategoryByIdService {

    private final CategoryRepository categoryRepository;

    public GetCategoryByIdServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<CategoryResponse> getById(Integer id) {
        Optional<Category> found = categoryRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("La categoría no existe", 404);
        }

        return ResponseBase.ok(CategoryResponse.from(found.get()));
    }
}