package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetOrderByIdService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;

import java.util.Optional;

public class GetOrderByIdServiceImpl implements GetOrderByIdService {

    private final OrderRepository orderRepository;
    private final OrderResponseMapper orderResponseMapper;

    public GetOrderByIdServiceImpl(OrderRepository orderRepository, OrderResponseMapper orderResponseMapper) {
        this.orderRepository = orderRepository;
        this.orderResponseMapper = orderResponseMapper;
    }

    @Override
    public ResponseBase<OrderResponse> getById(Long id) {
        Optional<Order> order = orderRepository.getById(id);
        if (order.isEmpty()) {
            return ResponseBase.fail("El pedido no existe", 404);
        }

        return ResponseBase.ok(orderResponseMapper.toResponse(order.get()));
    }
}
