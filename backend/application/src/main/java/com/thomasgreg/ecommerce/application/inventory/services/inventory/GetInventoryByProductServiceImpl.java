package com.thomasgreg.ecommerce.application.inventory.services.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.GetInventoryByProductService;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;

public class GetInventoryByProductServiceImpl implements GetInventoryByProductService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public GetInventoryByProductServiceImpl(InventoryRepository inventoryRepository,
                                            ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public ResponseBase<InventoryResponse> getByProduct(Integer productId) {
        if (productRepository.getById(productId).isEmpty()) {
            return ResponseBase.fail("El producto no existe", 404);
        }

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> newInventory(productId));

        return ResponseBase.ok(InventoryResponse.from(inventory));
    }

    private Inventory newInventory(Integer productId) {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        return inventory;
    }
}