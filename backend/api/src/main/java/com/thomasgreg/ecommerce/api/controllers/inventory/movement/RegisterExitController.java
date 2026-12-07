package com.thomasgreg.ecommerce.api.controllers.inventory.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryMovementRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.RegisterExitService;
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
public class RegisterExitController {

    private final RegisterExitService registerExitService;

    public RegisterExitController(RegisterExitService registerExitService) {
        this.registerExitService = registerExitService;
    }

    @PostMapping("/exits")
    public ResponseEntity<ResponseBase<InventoryResponse>> register(@RequestBody InventoryMovementRequest request) {
        ResponseBase<InventoryResponse> response = registerExitService.register(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}