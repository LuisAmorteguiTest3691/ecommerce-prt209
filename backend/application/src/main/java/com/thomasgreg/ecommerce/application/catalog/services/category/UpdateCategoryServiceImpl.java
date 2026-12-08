package com.thomasgreg.ecommerce.application.catalog.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.category.CategoryRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.UpdateCategoryService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Locale;
import java.util.Optional;

public class UpdateCategoryServiceImpl implements UpdateCategoryService {

    private final CategoryRepository categoryRepository;

    public UpdateCategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<CategoryResponse> update(Integer id, CategoryRequest request) {
        Optional<Category> found = categoryRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("La categoría no existe", 404);
        }

        Category category = found.get();
        String code = request.code().trim().toUpperCase(Locale.ROOT);

        if (!code.equals(category.getCode()) && categoryRepository.existsByCode(code)) {
            return ResponseBase.fail("Ya existe una categoría con el código " + code, 400);
        }

        category.setCode(code);
        category.setName(request.name().trim());
        category.setDescription(request.description());

        categoryRepository.update(category);

        return ResponseBase.ok(CategoryResponse.from(category), "Categoría actualizada exitosamente");
    }
}
