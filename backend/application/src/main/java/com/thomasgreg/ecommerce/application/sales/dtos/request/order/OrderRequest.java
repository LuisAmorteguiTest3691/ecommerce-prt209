package com.thomasgreg.ecommerce.application.sales.dtos.request.order;

import java.util.List;

public record OrderRequest(List<OrderItemRequest> items, Boolean randomOrder) {
}
