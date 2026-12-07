package com.thomasgreg.ecommerce.api.controllers.catalog.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.GetCategoriesService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalog/categories")
@Tag(name = "Categorías")
public class GetCategoriesController {

    private final GetCategoriesService getCategoriesService;

    public GetCategoriesController(GetCategoriesService getCategoriesService) {
        this.getCategoriesService = getCategoriesService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<List<CategoryResponse>>> getAll() {
        ResponseBase<List<CategoryResponse>> response = getCategoriesService.getAll();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}