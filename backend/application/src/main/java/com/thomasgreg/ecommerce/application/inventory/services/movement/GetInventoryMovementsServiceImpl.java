package com.thomasgreg.ecommerce.application.inventory.services.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.movement.InventoryMovementResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.GetInventoryMovementsService;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;

import java.util.List;

public class GetInventoryMovementsServiceImpl implements GetInventoryMovementsService {

    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductRepository productRepository;

    public GetInventoryMovementsServiceImpl(InventoryMovementRepository inventoryMovementRepository,
                                            ProductRepository productRepository) {
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.productRepository = productRepository;
    }

    @Override
    public ResponseBase<List<InventoryMovementResponse>> getByProduct(Integer productId) {
        if (productRepository.getById(productId).isEmpty()) {
            return ResponseBase.fail("El producto no existe", 404);
        }

        List<InventoryMovementResponse> movements = inventoryMovementRepository.findByProductId(productId).stream()
                .map(InventoryMovementResponse::from)
                .toList();

        return ResponseBase.ok(movements);
    }
}