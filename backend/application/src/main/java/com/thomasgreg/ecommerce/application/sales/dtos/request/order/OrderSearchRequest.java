package com.thomasgreg.ecommerce.application.sales.dtos.request.order;

public record OrderSearchRequest(Short statusId, Integer page, Integer size) {
}
