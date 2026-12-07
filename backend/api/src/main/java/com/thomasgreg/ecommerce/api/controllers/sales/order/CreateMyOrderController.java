package com.thomasgreg.ecommerce.api.controllers.sales.order;

import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CreateMyOrderService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/orders")
@Tag(name = "Pedidos")
public class CreateMyOrderController {

    private final CreateMyOrderService createMyOrderService;

    public CreateMyOrderController(CreateMyOrderService createMyOrderService) {
        this.createMyOrderService = createMyOrderService;
    }

    @PostMapping("/me")
    public ResponseEntity<ResponseBase<OrderResponse>> create(@RequestBody OrderRequest request) {
        ResponseBase<OrderResponse> response = createMyOrderService.create(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
