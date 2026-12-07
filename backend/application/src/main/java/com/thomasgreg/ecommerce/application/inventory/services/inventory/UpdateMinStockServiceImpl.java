package com.thomasgreg.ecommerce.application.inventory.services.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.inventory.MinStockRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.UpdateMinStockService;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;

public class UpdateMinStockServiceImpl implements UpdateMinStockService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public UpdateMinStockServiceImpl(InventoryRepository inventoryRepository, ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public ResponseBase<InventoryResponse> update(Integer productId, MinStockRequest request) {
        if (productRepository.getById(productId).isEmpty()) {
            return ResponseBase.fail("El producto no existe", 404);
        }

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> newInventory(productId));
        inventory.setMinStock(request.minStock());

        if (inventory.getId() == null) {
            inventoryRepository.add(inventory);
        } else {
            inventoryRepository.update(inventory);
        }

        return ResponseBase.ok(InventoryResponse.from(inventory), "Stock mínimo actualizado exitosamente");
    }

    private Inventory newInventory(Integer productId) {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        return inventory;
    }
}