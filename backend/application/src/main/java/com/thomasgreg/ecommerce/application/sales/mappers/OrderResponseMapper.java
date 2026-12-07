package com.thomasgreg.ecommerce.application.sales.mappers;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountTypeRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderItem;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class OrderResponseMapper {

    private final ProductRepository productRepository;
    private final DiscountTypeRepository discountTypeRepository;

    public OrderResponseMapper(ProductRepository productRepository, DiscountTypeRepository discountTypeRepository) {
        this.productRepository = productRepository;
        this.discountTypeRepository = discountTypeRepository;
    }

    public OrderResponse toResponse(Order order) {
        return toResponses(List.of(order)).getFirst();
    }

    public List<OrderResponse> toResponses(List<Order> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }

        Map<Integer, Product> products = orders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getProductId)
                .distinct()
                .map(productRepository::getById)
                .flatMap(Optional::stream)
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        Map<Short, DiscountType> discountTypes = discountTypeRepository.getAll().stream()
                .collect(Collectors.toMap(DiscountType::getId, Function.identity()));

        return orders.stream()
                .map(order -> OrderResponse.from(order, products, discountTypes))
                .toList();
    }
}
