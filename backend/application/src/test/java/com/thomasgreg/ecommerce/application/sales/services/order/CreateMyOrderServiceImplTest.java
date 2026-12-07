package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.promotions.interfaces.services.discount.DiscountCalculatorService;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderItemRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;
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

import java.util.List;
import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.customer;
import static com.thomasgreg.ecommerce.application.support.TestData.inventory;
import static com.thomasgreg.ecommerce.application.support.TestData.product;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateMyOrderServiceImplTest {

    private static final int USER_ID = 5;
    private static final int CUSTOMER_ID = 10;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private DiscountPeriodRepository discountPeriodRepository;

    @Mock
    private DiscountCalculatorService discountCalculatorService;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private OrderResponseMapper orderResponseMapper;

    @Mock
    private AuditService auditService;

    private CreateMyOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CreateMyOrderServiceImpl(orderRepository, customerRepository, productRepository,
                inventoryRepository, discountPeriodRepository, discountCalculatorService, currentUserService,
                orderResponseMapper, auditService);
    }

    @Test
    void create_whenUserIsNotIdentified_returns401() {
        when(currentUserService.getUserId()).thenReturn(null);

        ResponseBase<OrderResponse> response = service.create(request(false, new OrderItemRequest(1, 1)));

        assertThat(response.getStatusCode()).isEqualTo(401);
        verifyNoInteractions(orderRepository);
    }

    @Test
    void create_whenUserHasNoCustomerProfile_returns400() {
        when(currentUserService.getUserId()).thenReturn(USER_ID);
        when(customerRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        ResponseBase<OrderResponse> response = service.create(request(false, new OrderItemRequest(1, 1)));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("Debes registrar tus datos de cliente antes de crear un pedido");
    }

    @Test
    void create_whenProductIsRepeated_returns400() {
        givenCustomer();

        ResponseBase<OrderResponse> response = service.create(request(false,
                new OrderItemRequest(1, 1), new OrderItemRequest(1, 2)));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("No puedes repetir un producto en el pedido");
        verifyNoInteractions(orderRepository);
    }

    @Test
    void create_whenProductIsInactive_returns400() {
        givenCustomer();
        Product product = product(1, "Teclado", "100.00");
        product.deactivate();
        when(productRepository.getById(1)).thenReturn(Optional.of(product));

        ResponseBase<OrderResponse> response = service.create(request(false, new OrderItemRequest(1, 1)));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).contains("no existe o no está disponible");
        verify(orderRepository, never()).add(any());
    }

    @Test
    void create_whenStockIsInsufficient_returns400() {
        givenCustomer();
        when(productRepository.getById(1)).thenReturn(Optional.of(product(1, "Teclado", "100.00")));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.of(inventory(1, 1, 1)));

        ResponseBase<OrderResponse> response = service.create(request(false, new OrderItemRequest(1, 3)));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("Stock insuficiente para el producto Teclado. Disponible: 1");
        verify(orderRepository, never()).add(any());
    }

    @Test
    void create_withoutActivePeriod_createsTheOrderAndAppliesDiscounts() {
        givenCustomer();
        givenProductWithStock();
        when(discountPeriodRepository.findActiveAt(any())).thenReturn(Optional.empty());
        givenOrderIsSaved();

        ResponseBase<OrderResponse> response = service.create(request(true, new OrderItemRequest(1, 2)));

        assertThat(response.getStatusCode()).isEqualTo(201);
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).add(captor.capture());
        Order order = captor.getValue();
        assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(order.isRandomOrder()).isTrue();
        assertThat(order.getOrderNumber()).startsWith("PED").hasSize(19);
        assertThat(order.getSubtotal()).isEqualByComparingTo("200.00");
        assertThat(order.getDiscountPeriodId()).isNull();
        verify(discountCalculatorService).applyDiscounts(eq(order), isNull());
        verify(auditService).register(eq(AuditAction.INSERT), eq("Order"), eq(55L), anyMap());
    }

    @Test
    void create_withActivePeriod_linksThePeriodAndPassesItToTheCalculator() {
        givenCustomer();
        givenProductWithStock();
        DiscountPeriod period = new DiscountPeriod();
        period.setId(3);
        when(discountPeriodRepository.findActiveAt(any())).thenReturn(Optional.of(period));
        givenOrderIsSaved();

        service.create(request(false, new OrderItemRequest(1, 1)));

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).add(captor.capture());
        assertThat(captor.getValue().getDiscountPeriodId()).isEqualTo(3);
        verify(discountCalculatorService).applyDiscounts(captor.getValue(), period);
    }

    private void givenCustomer() {
        when(currentUserService.getUserId()).thenReturn(USER_ID);
        when(customerRepository.findByUserId(USER_ID)).thenReturn(Optional.of(customer(CUSTOMER_ID, USER_ID)));
    }

    private void givenProductWithStock() {
        when(productRepository.getById(1)).thenReturn(Optional.of(product(1, "Teclado", "100.00")));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.of(inventory(1, 1, 10)));
    }

    private void givenOrderIsSaved() {
        when(orderRepository.add(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(55L);
            return order;
        });
    }

    private OrderRequest request(boolean randomOrder, OrderItemRequest... items) {
        return new OrderRequest(List.of(items), randomOrder);
    }
}
