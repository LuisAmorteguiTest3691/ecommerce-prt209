package com.thomasgreg.ecommerce.application.sales.interfaces.services.order;

import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderSearchRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface GetOrdersService {

    ResponseBase<PagedResponse<OrderResponse>> search(OrderSearchRequest request);
}
