package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.PayMyOrderService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.common.repositories.UnitOfWork;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.entities.MovementType;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderItem;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;

public class PayMyOrderServiceImpl implements PayMyOrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final UnitOfWork unitOfWork;
    private final CurrentUserService currentUserService;
    private final OrderResponseMapper orderResponseMapper;
    private final AuditService auditService;

    public PayMyOrderServiceImpl(OrderRepository orderRepository,
                                 CustomerRepository customerRepository,
                                 InventoryRepository inventoryRepository,
                                 InventoryMovementRepository inventoryMovementRepository,
                                 UnitOfWork unitOfWork,
                                 CurrentUserService currentUserService,
                                 OrderResponseMapper orderResponseMapper,
                                 AuditService auditService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.unitOfWork = unitOfWork;
        this.currentUserService = currentUserService;
        this.orderResponseMapper = orderResponseMapper;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<OrderResponse> pay(Long id) {
        Integer userId = currentUserService.getUserId();
        if (userId == null) {
            return ResponseBase.fail("No fue posible identificar al usuario", 401);
        }

        Optional<Customer> customer = customerRepository.findByUserId(userId);
        Optional<Order> found = orderRepository.getById(id);
        if (customer.isEmpty() || found.isEmpty() || !found.get().getCustomerId().equals(customer.get().getId())) {
            return ResponseBase.fail("El pedido no existe", 404);
        }

        Order order = found.get();
        if (!order.isPending()) {
            return ResponseBase.fail("Solo se pueden pagar pedidos pendientes", 400);
        }

        String userName = currentUserService.getUserName();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        unitOfWork.executeInTransaction(() -> {
            for (OrderItem item : order.getItems()) {
                Inventory inventory = inventoryRepository.findByProductId(item.getProductId())
                        .orElseThrow(() -> new BusinessException(
                                "Stock insuficiente para el producto " + item.getProductId()));
                inventory.decrease(item.getQuantity());
                inventoryRepository.update(inventory);

                inventoryMovementRepository.add(new InventoryMovement(
                        order.getId(),
                        item.getProductId(),
                        MovementType.OUT,
                        item.getQuantity(),
                        "Venta del pedido " + order.getOrderNumber(),
                        now,
                        userName));
            }

            order.pay();
            orderRepository.update(order);
        });

        auditService.register(AuditAction.UPDATE, "Order", order.getId(), Map.of(
                "orderNumber", order.getOrderNumber(),
                "status", OrderResponse.PAID));

        return ResponseBase.ok(orderResponseMapper.toResponse(order), "Pedido pagado exitosamente");
    }
}
