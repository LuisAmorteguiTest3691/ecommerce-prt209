package com.thomasgreg.ecommerce.api.controllers.catalog.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.ActivateProductService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/products")
@Tag(name = "Productos")
public class ActivateProductController {

    private final ActivateProductService activateProductService;

    public ActivateProductController(ActivateProductService activateProductService) {
        this.activateProductService = activateProductService;
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ResponseBase<ProductResponse>> activate(@PathVariable Integer id) {
        ResponseBase<ProductResponse> response = activateProductService.activate(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}