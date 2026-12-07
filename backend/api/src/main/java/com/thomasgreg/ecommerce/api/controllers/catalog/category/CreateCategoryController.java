package com.thomasgreg.ecommerce.api.controllers.catalog.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.category.CategoryRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.CreateCategoryService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/categories")
@Tag(name = "Categorías")
public class CreateCategoryController {

    private final CreateCategoryService createCategoryService;

    public CreateCategoryController(CreateCategoryService createCategoryService) {
        this.createCategoryService = createCategoryService;
    }

    @PostMapping
    public ResponseEntity<ResponseBase<CategoryResponse>> create(@RequestBody CategoryRequest request) {
        ResponseBase<CategoryResponse> response = createCategoryService.create(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}