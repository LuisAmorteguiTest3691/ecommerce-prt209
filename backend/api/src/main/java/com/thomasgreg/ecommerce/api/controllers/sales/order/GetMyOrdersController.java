package com.thomasgreg.ecommerce.api.controllers.sales.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetMyOrdersService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sales/orders")
@Tag(name = "Pedidos")
public class GetMyOrdersController {

    private final GetMyOrdersService getMyOrdersService;

    public GetMyOrdersController(GetMyOrdersService getMyOrdersService) {
        this.getMyOrdersService = getMyOrdersService;
    }

    @GetMapping("/me")
    public ResponseEntity<ResponseBase<List<OrderResponse>>> getMine() {
        ResponseBase<List<OrderResponse>> response = getMyOrdersService.getMine();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
