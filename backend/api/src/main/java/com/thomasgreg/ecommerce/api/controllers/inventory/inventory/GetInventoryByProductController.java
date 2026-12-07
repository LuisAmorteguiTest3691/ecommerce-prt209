package com.thomasgreg.ecommerce.api.controllers.inventory.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.GetInventoryByProductService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventario")
public class GetInventoryByProductController {

    private final GetInventoryByProductService getInventoryByProductService;

    public GetInventoryByProductController(GetInventoryByProductService getInventoryByProductService) {
        this.getInventoryByProductService = getInventoryByProductService;
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ResponseBase<InventoryResponse>> getByProduct(@PathVariable Integer productId) {
        ResponseBase<InventoryResponse> response = getInventoryByProductService.getByProduct(productId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}