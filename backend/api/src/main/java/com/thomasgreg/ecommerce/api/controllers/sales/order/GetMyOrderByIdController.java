package com.thomasgreg.ecommerce.api.controllers.sales.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetMyOrderByIdService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/orders")
@Tag(name = "Pedidos")
public class GetMyOrderByIdController {

    private final GetMyOrderByIdService getMyOrderByIdService;

    public GetMyOrderByIdController(GetMyOrderByIdService getMyOrderByIdService) {
        this.getMyOrderByIdService = getMyOrderByIdService;
    }

    @GetMapping("/me/{id}")
    public ResponseEntity<ResponseBase<OrderResponse>> getMine(@PathVariable Long id) {
        ResponseBase<OrderResponse> response = getMyOrderByIdService.getMine(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
