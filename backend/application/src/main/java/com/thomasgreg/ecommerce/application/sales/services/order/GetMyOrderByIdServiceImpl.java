package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetMyOrderByIdService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.util.Optional;

public class GetMyOrderByIdServiceImpl implements GetMyOrderByIdService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CurrentUserService currentUserService;
    private final OrderResponseMapper orderResponseMapper;

    public GetMyOrderByIdServiceImpl(OrderRepository orderRepository,
                                     CustomerRepository customerRepository,
                                     CurrentUserService currentUserService,
                                     OrderResponseMapper orderResponseMapper) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.currentUserService = currentUserService;
        this.orderResponseMapper = orderResponseMapper;
    }

    @Override
    public ResponseBase<OrderResponse> getMine(Long id) {
        Integer userId = currentUserService.getUserId();
        if (userId == null) {
            return ResponseBase.fail("No fue posible identificar al usuario", 401);
        }

        Optional<Customer> customer = customerRepository.findByUserId(userId);
        Optional<Order> order = orderRepository.getById(id);
        if (customer.isEmpty() || order.isEmpty() || !order.get().getCustomerId().equals(customer.get().getId())) {
            return ResponseBase.fail("El pedido no existe", 404);
        }

        return ResponseBase.ok(orderResponseMapper.toResponse(order.get()));
    }
}
