package com.thomasgreg.ecommerce.api.controllers.catalog.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.GetCategoryByIdService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/categories")
@Tag(name = "Categorías")
public class GetCategoryByIdController {

    private final GetCategoryByIdService getCategoryByIdService;

    public GetCategoryByIdController(GetCategoryByIdService getCategoryByIdService) {
        this.getCategoryByIdService = getCategoryByIdService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<CategoryResponse>> getById(@PathVariable Integer id) {
        ResponseBase<CategoryResponse> response = getCategoryByIdService.getById(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}