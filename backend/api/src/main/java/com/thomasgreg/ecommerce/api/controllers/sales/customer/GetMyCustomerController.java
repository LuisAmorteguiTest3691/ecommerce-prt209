package com.thomasgreg.ecommerce.api.controllers.sales.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.GetMyCustomerService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/customers")
@Tag(name = "Clientes")
public class GetMyCustomerController {

    private final GetMyCustomerService getMyCustomerService;

    public GetMyCustomerController(GetMyCustomerService getMyCustomerService) {
        this.getMyCustomerService = getMyCustomerService;
    }

    @GetMapping("/me")
    public ResponseEntity<ResponseBase<CustomerResponse>> getMine() {
        ResponseBase<CustomerResponse> response = getMyCustomerService.getMine();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}