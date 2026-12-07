package com.thomasgreg.ecommerce.application.sales.dtos.response.order;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

public record OrderResponse(
        Long id,
        String orderNumber,
        Integer customerId,
        Integer discountPeriodId,
        String status,
        OffsetDateTime orderDate,
        boolean randomOrder,
        BigDecimal subtotal,
        BigDecimal discountTotal,
        BigDecimal total,
        List<OrderItemResponse> items,
        List<OrderDiscountResponse> discounts
) {

    public static final String PENDING = "PENDING";
    public static final String PAID = "PAID";
    public static final String CANCELLED = "CANCELLED";

    public static OrderResponse from(Order order, Map<Integer, Product> products,
                                     Map<Short, DiscountType> discountTypes) {
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getDiscountPeriodId(),
                statusCode(order.getOrderStatusId()),
                order.getOrderDate() == null ? null : order.getOrderDate().atOffset(ZoneOffset.UTC),
                order.isRandomOrder(),
                order.getSubtotal(),
                order.getDiscountTotal(),
                order.getTotal(),
                order.getItems().stream()
                        .map(item -> OrderItemResponse.from(item, products.get(item.getProductId())))
                        .toList(),
                order.getDiscounts().stream()
                        .map(discount -> OrderDiscountResponse.from(discount,
                                discountTypes.get(discount.getDiscountTypeId())))
                        .toList());
    }

    private static String statusCode(Short orderStatusId) {
        if (orderStatusId == null) {
            return null;
        }

        return switch (orderStatusId) {
            case OrderStatus.PENDING -> PENDING;
            case OrderStatus.PAID -> PAID;
            case OrderStatus.CANCELLED -> CANCELLED;
            default -> null;
        };
    }
}
