package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetMyOrdersService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.util.List;
import java.util.Optional;

public class GetMyOrdersServiceImpl implements GetMyOrdersService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CurrentUserService currentUserService;
    private final OrderResponseMapper orderResponseMapper;

    public GetMyOrdersServiceImpl(OrderRepository orderRepository,
                                  CustomerRepository customerRepository,
                                  CurrentUserService currentUserService,
                                  OrderResponseMapper orderResponseMapper) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.currentUserService = currentUserService;
        this.orderResponseMapper = orderResponseMapper;
    }

    @Override
    public ResponseBase<List<OrderResponse>> getMine() {
        Integer userId = currentUserService.getUserId();
        if (userId == null) {
            return ResponseBase.fail("No fue posible identificar al usuario", 401);
        }

        Optional<Customer> customer = customerRepository.findByUserId(userId);
        if (customer.isEmpty()) {
            return ResponseBase.ok(List.of());
        }

        return ResponseBase.ok(orderResponseMapper.toResponses(orderRepository.findByCustomerId(customer.get().getId())));
    }
}
