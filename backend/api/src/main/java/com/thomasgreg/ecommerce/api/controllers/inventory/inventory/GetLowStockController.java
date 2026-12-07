package com.thomasgreg.ecommerce.api.controllers.inventory.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.GetLowStockService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventario")
public class GetLowStockController {

    private final GetLowStockService getLowStockService;

    public GetLowStockController(GetLowStockService getLowStockService) {
        this.getLowStockService = getLowStockService;
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ResponseBase<List<InventoryResponse>>> getAll() {
        ResponseBase<List<InventoryResponse>> response = getLowStockService.getAll();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}