package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CancelMyOrderService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.util.Map;
import java.util.Optional;

public class CancelMyOrderServiceImpl implements CancelMyOrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CurrentUserService currentUserService;
    private final OrderResponseMapper orderResponseMapper;
    private final AuditService auditService;

    public CancelMyOrderServiceImpl(OrderRepository orderRepository,
                                    CustomerRepository customerRepository,
                                    CurrentUserService currentUserService,
                                    OrderResponseMapper orderResponseMapper,
                                    AuditService auditService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.currentUserService = currentUserService;
        this.orderResponseMapper = orderResponseMapper;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<OrderResponse> cancel(Long id) {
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
            return ResponseBase.fail("Solo puedes cancelar pedidos pendientes", 400);
        }

        order.cancel();
        orderRepository.update(order);

        auditService.register(AuditAction.UPDATE, "Order", order.getId(), Map.of(
                "orderNumber", order.getOrderNumber(),
                "status", OrderResponse.CANCELLED));

        return ResponseBase.ok(orderResponseMapper.toResponse(order), "Pedido cancelado exitosamente");
    }
}
