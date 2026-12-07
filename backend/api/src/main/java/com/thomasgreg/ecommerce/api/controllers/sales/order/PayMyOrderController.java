package com.thomasgreg.ecommerce.api.controllers.sales.order;

import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.PayMyOrderService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/orders")
@Tag(name = "Pedidos")
public class PayMyOrderController {

    private final PayMyOrderService payMyOrderService;

    public PayMyOrderController(PayMyOrderService payMyOrderService) {
        this.payMyOrderService = payMyOrderService;
    }

    @PatchMapping("/me/{id}/pay")
    public ResponseEntity<ResponseBase<OrderResponse>> pay(@PathVariable Long id) {
        ResponseBase<OrderResponse> response = payMyOrderService.pay(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
