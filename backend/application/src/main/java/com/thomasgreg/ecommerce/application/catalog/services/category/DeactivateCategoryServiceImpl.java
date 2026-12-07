package com.thomasgreg.ecommerce.application.catalog.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.DeactivateCategoryService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Optional;

public class DeactivateCategoryServiceImpl implements DeactivateCategoryService {

    private final CategoryRepository categoryRepository;

    public DeactivateCategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<CategoryResponse> deactivate(Integer id) {
        Optional<Category> found = categoryRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("La categoría no existe", 404);
        }

        Category category = found.get();
        category.deactivate();
        categoryRepository.update(category);

        return ResponseBase.ok(CategoryResponse.from(category), "Categoría desactivada exitosamente");
    }
}