package com.thomasgreg.ecommerce.api.controllers.sales.order;

import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderSearchRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetOrdersService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/orders")
@Tag(name = "Pedidos (administración)")
public class GetOrdersController {

    private final GetOrdersService getOrdersService;

    public GetOrdersController(GetOrdersService getOrdersService) {
        this.getOrdersService = getOrdersService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<PagedResponse<OrderResponse>>> search(
            @ParameterObject @ModelAttribute OrderSearchRequest request) {
        ResponseBase<PagedResponse<OrderResponse>> response = getOrdersService.search(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
