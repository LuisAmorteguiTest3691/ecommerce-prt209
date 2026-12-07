package com.thomasgreg.ecommerce.application.sales.interfaces.services.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetMyOrdersService {

    ResponseBase<List<OrderResponse>> getMine();
}
