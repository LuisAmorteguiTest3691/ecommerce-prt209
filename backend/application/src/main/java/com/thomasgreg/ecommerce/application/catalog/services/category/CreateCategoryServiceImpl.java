package com.thomasgreg.ecommerce.application.catalog.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.category.CategoryRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.CreateCategoryService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Locale;

public class CreateCategoryServiceImpl implements CreateCategoryService {

    private final CategoryRepository categoryRepository;

    public CreateCategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<CategoryResponse> create(CategoryRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);

        if (categoryRepository.existsByCode(code)) {
            return ResponseBase.fail("Ya existe una categoría con el código " + code, 400);
        }

        Category category = new Category();
        category.setCode(code);
        category.setName(request.name().trim());
        category.setDescription(request.description());

        Category saved = categoryRepository.add(category);

        return new ResponseBase<>("Categoría creada exitosamente", 201, CategoryResponse.from(saved), true);
    }
}
