package com.thomasgreg.ecommerce.api.controllers.catalog.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.GetProductByIdService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/products")
@Tag(name = "Productos")
public class GetProductByIdController {

    private final GetProductByIdService getProductByIdService;

    public GetProductByIdController(GetProductByIdService getProductByIdService) {
        this.getProductByIdService = getProductByIdService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<ProductResponse>> getById(@PathVariable Integer id) {
        ResponseBase<ProductResponse> response = getProductByIdService.getById(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}