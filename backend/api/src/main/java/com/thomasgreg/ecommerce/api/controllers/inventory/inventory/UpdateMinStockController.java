package com.thomasgreg.ecommerce.api.controllers.inventory.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.inventory.MinStockRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.UpdateMinStockService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventario")
public class UpdateMinStockController {

    private final UpdateMinStockService updateMinStockService;

    public UpdateMinStockController(UpdateMinStockService updateMinStockService) {
        this.updateMinStockService = updateMinStockService;
    }

    @PatchMapping("/products/{productId}/min-stock")
    public ResponseEntity<ResponseBase<InventoryResponse>> update(@PathVariable Integer productId,
                                                                  @RequestBody MinStockRequest request) {
        ResponseBase<InventoryResponse> response = updateMinStockService.update(productId, request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}