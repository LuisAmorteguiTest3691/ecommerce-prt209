package com.thomasgreg.ecommerce.application.catalog.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.GetCategoriesService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Comparator;
import java.util.List;

public class GetCategoriesServiceImpl implements GetCategoriesService {

    private final CategoryRepository categoryRepository;

    public GetCategoriesServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<List<CategoryResponse>> getAll() {
        List<CategoryResponse> categories = categoryRepository.getAll().stream()
                .sorted(Comparator.comparing(Category::getName))
                .map(CategoryResponse::from)
                .toList();

        return ResponseBase.ok(categories);
    }
}