package com.thomasgreg.ecommerce.application.sales.interfaces.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface GetMyOrderByIdService {

    ResponseBase<OrderResponse> getMine(Long id);
}
