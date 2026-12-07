package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.application.support.ImmediateUnitOfWork;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.entities.MovementType;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.customer;
import static com.thomasgreg.ecommerce.application.support.TestData.inventory;
import static com.thomasgreg.ecommerce.application.support.TestData.order;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayMyOrderServiceImplTest {

    private static final int USER_ID = 5;
    private static final int CUSTOMER_ID = 10;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryMovementRepository inventoryMovementRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private OrderResponseMapper orderResponseMapper;

    @Mock
    private AuditService auditService;

    private PayMyOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PayMyOrderServiceImpl(orderRepository, customerRepository, inventoryRepository,
                inventoryMovementRepository, new ImmediateUnitOfWork(), currentUserService, orderResponseMapper,
                auditService);
        when(currentUserService.getUserId()).thenReturn(USER_ID);
        when(customerRepository.findByUserId(USER_ID)).thenReturn(Optional.of(customer(CUSTOMER_ID, USER_ID)));
    }

    @Test
    void pay_decreasesStockRegistersOutMovementAndMarksTheOrderAsPaid() {
        Order order = order(55L, CUSTOMER_ID, 1, 2, "100.00");
        Inventory inventory = inventory(1, 1, 5);
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.of(inventory));
        when(currentUserService.getUserName()).thenReturn("cliente");

        ResponseBase<OrderResponse> response = service.pay(55L);

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(order.isPaid()).isTrue();
        assertThat(inventory.getQuantity()).isEqualTo(3);
        verify(inventoryRepository).update(inventory);
        verify(orderRepository).update(order);

        ArgumentCaptor<InventoryMovement> movement = ArgumentCaptor.forClass(InventoryMovement.class);
        verify(inventoryMovementRepository).add(movement.capture());
        assertThat(movement.getValue().getMovementTypeId()).isEqualTo(MovementType.OUT);
        assertThat(movement.getValue().getOrderId()).isEqualTo(55L);
        assertThat(movement.getValue().getQuantity()).isEqualTo(2);
        assertThat(movement.getValue().getCreatedBy()).isEqualTo("cliente");
    }

    @Test
    void pay_whenOrderBelongsToAnotherCustomer_returns404() {
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order(55L, 99, 1, 1, "10.00")));

        ResponseBase<OrderResponse> response = service.pay(55L);

        assertThat(response.getStatusCode()).isEqualTo(404);
        verify(orderRepository, never()).update(any());
    }

    @Test
    void pay_whenOrderIsNotPending_returns400() {
        Order order = order(55L, CUSTOMER_ID, 1, 1, "10.00");
        order.cancel();
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));

        ResponseBase<OrderResponse> response = service.pay(55L);

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("Solo se pueden pagar pedidos pendientes");
    }

    @Test
    void pay_whenStockIsInsufficient_throwsAndDoesNotPayTheOrder() {
        Order order = order(55L, CUSTOMER_ID, 1, 3, "10.00");
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.of(inventory(1, 1, 1)));

        assertThatThrownBy(() -> service.pay(55L)).isInstanceOf(BusinessException.class);

        assertThat(order.isPending()).isTrue();
        verify(orderRepository, never()).update(any());
        verify(inventoryMovementRepository, never()).add(any());
    }
}
