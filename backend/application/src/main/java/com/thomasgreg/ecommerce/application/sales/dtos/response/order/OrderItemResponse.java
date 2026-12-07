package com.thomasgreg.ecommerce.application.sales.dtos.response.order;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(
        Integer productId,
        String productSku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {

    public static OrderItemResponse from(OrderItem item, Product product) {
        return new OrderItemResponse(
                item.getProductId(),
                product == null ? null : product.getSku(),
                product == null ? null : product.getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal());
    }
}
