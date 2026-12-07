package com.thomasgreg.ecommerce.api.controllers.catalog.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.category.CategoryRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.UpdateCategoryService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/categories")
@Tag(name = "Categorías")
public class UpdateCategoryController {

    private final UpdateCategoryService updateCategoryService;

    public UpdateCategoryController(UpdateCategoryService updateCategoryService) {
        this.updateCategoryService = updateCategoryService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<CategoryResponse>> update(@PathVariable Integer id,
                                                                 @RequestBody CategoryRequest request) {
        ResponseBase<CategoryResponse> response = updateCategoryService.update(id, request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}