package com.thomasgreg.ecommerce.api.controllers.inventory.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.movement.InventoryMovementResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.GetInventoryMovementsService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventario")
public class GetInventoryMovementsController {

    private final GetInventoryMovementsService getInventoryMovementsService;

    public GetInventoryMovementsController(GetInventoryMovementsService getInventoryMovementsService) {
        this.getInventoryMovementsService = getInventoryMovementsService;
    }

    @GetMapping("/products/{productId}/movements")
    public ResponseEntity<ResponseBase<List<InventoryMovementResponse>>> getByProduct(@PathVariable Integer productId) {
        ResponseBase<List<InventoryMovementResponse>> response = getInventoryMovementsService.getByProduct(productId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}