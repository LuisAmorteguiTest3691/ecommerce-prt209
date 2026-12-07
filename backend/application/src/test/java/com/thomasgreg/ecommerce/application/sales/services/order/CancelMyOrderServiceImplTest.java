package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.customer;
import static com.thomasgreg.ecommerce.application.support.TestData.order;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CancelMyOrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private OrderResponseMapper orderResponseMapper;

    @Mock
    private AuditService auditService;

    private CancelMyOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CancelMyOrderServiceImpl(orderRepository, customerRepository, currentUserService,
                orderResponseMapper, auditService);
        when(currentUserService.getUserId()).thenReturn(5);
        when(customerRepository.findByUserId(5)).thenReturn(Optional.of(customer(10, 5)));
    }

    @Test
    void cancel_pendingOrder_cancelsIt() {
        Order order = order(55L, 10, 1, 1, "10.00");
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));

        ResponseBase<OrderResponse> response = service.cancel(55L);

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(order.isCancelled()).isTrue();
        verify(orderRepository).update(order);
    }

    @Test
    void cancel_paidOrder_returns400() {
        Order order = order(55L, 10, 1, 1, "10.00");
        order.pay();
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order));

        ResponseBase<OrderResponse> response = service.cancel(55L);

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("Solo puedes cancelar pedidos pendientes");
        verify(orderRepository, never()).update(any());
    }

    @Test
    void cancel_orderOfAnotherCustomer_returns404() {
        when(orderRepository.getById(55L)).thenReturn(Optional.of(order(55L, 99, 1, 1, "10.00")));

        ResponseBase<OrderResponse> response = service.cancel(55L);

        assertThat(response.getStatusCode()).isEqualTo(404);
    }
}
