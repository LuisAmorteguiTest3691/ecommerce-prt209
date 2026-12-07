package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CancelOrderService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.repositories.UnitOfWork;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.entities.MovementType;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderItem;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;

public class CancelOrderServiceImpl implements CancelOrderService {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final UnitOfWork unitOfWork;
    private final CurrentUserService currentUserService;
    private final OrderResponseMapper orderResponseMapper;
    private final AuditService auditService;

    public CancelOrderServiceImpl(OrderRepository orderRepository,
                                  InventoryRepository inventoryRepository,
                                  InventoryMovementRepository inventoryMovementRepository,
                                  UnitOfWork unitOfWork,
                                  CurrentUserService currentUserService,
                                  OrderResponseMapper orderResponseMapper,
                                  AuditService auditService) {
        this.orderRepository = orderRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.unitOfWork = unitOfWork;
        this.currentUserService = currentUserService;
        this.orderResponseMapper = orderResponseMapper;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<OrderResponse> cancel(Long id) {
        Optional<Order> found = orderRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El pedido no existe", 404);
        }

        Order order = found.get();
        if (order.isCancelled()) {
            return ResponseBase.fail("El pedido ya está cancelado", 400);
        }

        boolean wasPaid = order.isPaid();
        String userName = currentUserService.getUserName();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        unitOfWork.executeInTransaction(() -> {
            if (wasPaid) {
                for (OrderItem item : order.getItems()) {
                    Inventory inventory = inventoryRepository.findByProductId(item.getProductId())
                            .orElseGet(() -> newInventory(item.getProductId()));
                    inventory.increase(item.getQuantity());
                    if (inventory.getId() == null) {
                        inventoryRepository.add(inventory);
                    } else {
                        inventoryRepository.update(inventory);
                    }

                    inventoryMovementRepository.add(new InventoryMovement(
                            order.getId(),
                            item.getProductId(),
                            MovementType.IN,
                            item.getQuantity(),
                            "Cancelación del pedido " + order.getOrderNumber(),
                            now,
                            userName));
                }
            }

            order.cancel();
            orderRepository.update(order);
        });

        auditService.register(AuditAction.UPDATE, "Order", order.getId(), Map.of(
                "orderNumber", order.getOrderNumber(),
                "status", OrderResponse.CANCELLED,
                "stockReturned", wasPaid));

        return ResponseBase.ok(orderResponseMapper.toResponse(order), "Pedido cancelado exitosamente");
    }

    private Inventory newInventory(Integer productId) {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        return inventory;
    }
}
