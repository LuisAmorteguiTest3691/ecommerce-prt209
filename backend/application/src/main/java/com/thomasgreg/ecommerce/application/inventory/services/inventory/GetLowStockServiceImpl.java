package com.thomasgreg.ecommerce.application.inventory.services.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.GetLowStockService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;

import java.util.List;

public class GetLowStockServiceImpl implements GetLowStockService {

    private final InventoryRepository inventoryRepository;

    public GetLowStockServiceImpl(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public ResponseBase<List<InventoryResponse>> getAll() {
        List<InventoryResponse> inventories = inventoryRepository.findLowStock().stream()
                .map(InventoryResponse::from)
                .toList();

        return ResponseBase.ok(inventories);
    }
}