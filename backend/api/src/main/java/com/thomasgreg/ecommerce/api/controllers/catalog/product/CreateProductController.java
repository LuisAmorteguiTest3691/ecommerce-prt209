package com.thomasgreg.ecommerce.api.controllers.catalog.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.CreateProductService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/products")
@Tag(name = "Productos")
public class CreateProductController {

    private final CreateProductService createProductService;

    public CreateProductController(CreateProductService createProductService) {
        this.createProductService = createProductService;
    }

    @PostMapping
    public ResponseEntity<ResponseBase<ProductResponse>> create(@RequestBody ProductRequest request) {
        ResponseBase<ProductResponse> response = createProductService.create(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}