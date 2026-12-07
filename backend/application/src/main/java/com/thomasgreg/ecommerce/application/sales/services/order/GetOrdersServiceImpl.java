package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderSearchRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetOrdersService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;

public class GetOrdersServiceImpl implements GetOrdersService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final OrderRepository orderRepository;
    private final OrderResponseMapper orderResponseMapper;

    public GetOrdersServiceImpl(OrderRepository orderRepository, OrderResponseMapper orderResponseMapper) {
        this.orderRepository = orderRepository;
        this.orderResponseMapper = orderResponseMapper;
    }

    @Override
    public ResponseBase<PagedResponse<OrderResponse>> search(OrderSearchRequest request) {
        int page = request.page() == null || request.page() < 0 ? 0 : request.page();
        int size = request.size() == null || request.size() <= 0 ? DEFAULT_PAGE_SIZE : Math.min(request.size(), MAX_PAGE_SIZE);

        PagedResult<Order> result = orderRepository.search(request.statusId(), page, size);

        return ResponseBase.ok(new PagedResponse<>(
                orderResponseMapper.toResponses(result.content()),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()));
    }
}
