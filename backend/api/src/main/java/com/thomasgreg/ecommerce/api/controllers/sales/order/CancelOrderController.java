package com.thomasgreg.ecommerce.api.controllers.sales.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CancelOrderService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/orders")
@Tag(name = "Pedidos (administración)")
public class CancelOrderController {

    private final CancelOrderService cancelOrderService;

    public CancelOrderController(CancelOrderService cancelOrderService) {
        this.cancelOrderService = cancelOrderService;
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ResponseBase<OrderResponse>> cancel(@PathVariable Long id) {
        ResponseBase<OrderResponse> response = cancelOrderService.cancel(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
