package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.application.support.ImmediateUnitOfWork;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.entities.MovementType;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.inventory;
import static com.thomasgreg.ecommerce.application.support.TestData.order;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CancelOrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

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

    private CancelOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CancelOrderServiceImpl(orderRepository, inventoryRepository, inventoryMovementRepository,
                new ImmediateUnitOfWork(), currentUserService, orderResponseMapper, auditService);
    }

    @Test
    void cancel_paidOrder_returnsStockWithInMovement() {
        Order order = order(55L, 10, 1, 2, "100.00");
        order.pay();
        Inventory inventory = inventory(1, 1, 3);
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.of(inventory));

        ResponseBase<OrderResponse> response = service.cancel(55L);

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(order.isCancelled()).isTrue();
        assertThat(inventory.getQuantity()).isEqualTo(5);
        ArgumentCaptor<InventoryMovement> movement = ArgumentCaptor.forClass(InventoryMovement.class);
        verify(inventoryMovementRepository).add(movement.capture());
        assertThat(movement.getValue().getMovementTypeId()).isEqualTo(MovementType.IN);
        assertThat(movement.getValue().getOrderId()).isEqualTo(55L);
        verify(orderRepository).update(order);
    }

    @Test
    void cancel_paidOrderWithoutInventoryRecord_createsTheInventory() {
        Order order = order(55L, 10, 1, 2, "100.00");
        order.pay();
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.empty());

        service.cancel(55L);

        ArgumentCaptor<Inventory> inventory = ArgumentCaptor.forClass(Inventory.class);
        verify(inventoryRepository).add(inventory.capture());
        assertThat(inventory.getValue().getQuantity()).isEqualTo(2);
    }

    @Test
    void cancel_pendingOrder_doesNotTouchInventory() {
        Order order = order(55L, 10, 1, 2, "100.00");
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));

        ResponseBase<OrderResponse> response = service.cancel(55L);

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(order.isCancelled()).isTrue();
        verifyNoInteractions(inventoryRepository, inventoryMovementRepository);
    }

    @Test
    void cancel_whenAlreadyCancelled_returns400() {
        Order order = order(55L, 10, 1, 2, "100.00");
        order.cancel();
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));

        ResponseBase<OrderResponse> response = service.cancel(55L);

        assertThat(response.getStatusCode()).isEqualTo(400);
        verify(orderRepository, never()).update(any());
    }

    @Test
    void cancel_whenOrderDoesNotExist_returns404() {
        when(orderRepository.getById(55L)).thenReturn(Optional.empty());

        ResponseBase<OrderResponse> response = service.cancel(55L);

        assertThat(response.getStatusCode()).isEqualTo(404);
    }
}
