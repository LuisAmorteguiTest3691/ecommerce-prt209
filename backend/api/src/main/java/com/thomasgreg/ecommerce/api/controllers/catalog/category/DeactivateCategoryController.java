package com.thomasgreg.ecommerce.api.controllers.catalog.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.DeactivateCategoryService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/categories")
@Tag(name = "Categorías")
public class DeactivateCategoryController {

    private final DeactivateCategoryService deactivateCategoryService;

    public DeactivateCategoryController(DeactivateCategoryService deactivateCategoryService) {
        this.deactivateCategoryService = deactivateCategoryService;
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ResponseBase<CategoryResponse>> deactivate(@PathVariable Integer id) {
        ResponseBase<CategoryResponse> response = deactivateCategoryService.deactivate(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}