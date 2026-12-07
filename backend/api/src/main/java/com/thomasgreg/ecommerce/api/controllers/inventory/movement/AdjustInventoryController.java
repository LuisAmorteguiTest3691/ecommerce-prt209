package com.thomasgreg.ecommerce.api.controllers.inventory.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryAdjustmentRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.AdjustInventoryService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventario")
public class AdjustInventoryController {

    private final AdjustInventoryService adjustInventoryService;

    public AdjustInventoryController(AdjustInventoryService adjustInventoryService) {
        this.adjustInventoryService = adjustInventoryService;
    }

    @PostMapping("/adjustments")
    public ResponseEntity<ResponseBase<InventoryResponse>> adjust(@RequestBody InventoryAdjustmentRequest request) {
        ResponseBase<InventoryResponse> response = adjustInventoryService.adjust(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
