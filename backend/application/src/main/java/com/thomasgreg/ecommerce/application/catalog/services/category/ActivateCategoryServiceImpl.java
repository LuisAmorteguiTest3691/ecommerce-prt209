package com.thomasgreg.ecommerce.application.catalog.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.ActivateCategoryService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Optional;

public class ActivateCategoryServiceImpl implements ActivateCategoryService {

    private final CategoryRepository categoryRepository;

    public ActivateCategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<CategoryResponse> activate(Integer id) {
        Optional<Category> found = categoryRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("La categoría no existe", 404);
        }

        Category category = found.get();
        category.activate();
        categoryRepository.update(category);

        return ResponseBase.ok(CategoryResponse.from(category), "Categoría activada exitosamente");
    }
}