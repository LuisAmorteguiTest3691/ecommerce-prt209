package com.thomasgreg.ecommerce.api.controllers.inventory.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryMovementRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.RegisterEntryService;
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
public class RegisterEntryController {

    private final RegisterEntryService registerEntryService;

    public RegisterEntryController(RegisterEntryService registerEntryService) {
        this.registerEntryService = registerEntryService;
    }

    @PostMapping("/entries")
    public ResponseEntity<ResponseBase<InventoryResponse>> register(@RequestBody InventoryMovementRequest request) {
        ResponseBase<InventoryResponse> response = registerEntryService.register(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}