package com.thomasgreg.ecommerce.application.inventory.services.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryAdjustmentRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.AdjustInventoryService;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.repositories.UnitOfWork;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.entities.MovementType;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

public class AdjustInventoryServiceImpl implements AdjustInventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductRepository productRepository;
    private final UnitOfWork unitOfWork;
    private final CurrentUserService currentUserService;

    public AdjustInventoryServiceImpl(InventoryRepository inventoryRepository,
                                      InventoryMovementRepository inventoryMovementRepository,
                                      ProductRepository productRepository,
                                      UnitOfWork unitOfWork,
                                      CurrentUserService currentUserService) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.productRepository = productRepository;
        this.unitOfWork = unitOfWork;
        this.currentUserService = currentUserService;
    }

    @Override
    public ResponseBase<InventoryResponse> adjust(InventoryAdjustmentRequest request) {
        if (productRepository.getById(request.productId()).isEmpty()) {
            return ResponseBase.fail("El producto no existe", 404);
        }

        Optional<Inventory> found = inventoryRepository.findByProductId(request.productId());
        Inventory inventory = found.orElseGet(() -> newInventory(request.productId()));
        int difference = Math.abs(request.newQuantity() - inventory.getQuantity());

        if (difference == 0) {
            return ResponseBase.fail("El inventario ya tiene la cantidad " + request.newQuantity(), 400);
        }

        unitOfWork.executeInTransaction(() -> {
            inventory.adjust(request.newQuantity());

            if (inventory.getId() == null) {
                inventoryRepository.add(inventory);
            } else {
                inventoryRepository.update(inventory);
            }

            inventoryMovementRepository.add(new InventoryMovement(
                    null,
                    request.productId(),
                    MovementType.ADJUST,
                    difference,
                    request.reason(),
                    LocalDateTime.now(ZoneOffset.UTC),
                    currentUserService.getUserName()));
        });

        return ResponseBase.ok(InventoryResponse.from(inventory), "Ajuste de inventario registrado exitosamente");
    }

    private Inventory newInventory(Integer productId) {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        return inventory;
    }
}