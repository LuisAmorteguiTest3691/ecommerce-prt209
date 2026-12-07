package com.thomasgreg.ecommerce.application.inventory.services.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryMovementRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.RegisterEntryService;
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

public class RegisterEntryServiceImpl implements RegisterEntryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductRepository productRepository;
    private final UnitOfWork unitOfWork;
    private final CurrentUserService currentUserService;

    public RegisterEntryServiceImpl(InventoryRepository inventoryRepository,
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
    public ResponseBase<InventoryResponse> register(InventoryMovementRequest request) {
        if (productRepository.getById(request.productId()).isEmpty()) {
            return ResponseBase.fail("El producto no existe", 404);
        }

        Inventory inventory = unitOfWork.executeInTransaction(() -> {
            Inventory current = inventoryRepository.findByProductId(request.productId())
                    .orElseGet(() -> newInventory(request.productId()));
            current.increase(request.quantity());

            if (current.getId() == null) {
                inventoryRepository.add(current);
            } else {
                inventoryRepository.update(current);
            }

            inventoryMovementRepository.add(new InventoryMovement(
                    null,
                    request.productId(),
                    MovementType.IN,
                    request.quantity(),
                    request.reason(),
                    LocalDateTime.now(ZoneOffset.UTC),
                    currentUserService.getUserName()));

            return current;
        });

        return ResponseBase.ok(InventoryResponse.from(inventory), "Entrada de inventario registrada exitosamente");
    }

    private Inventory newInventory(Integer productId) {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        return inventory;
    }
}