package com.thomasgreg.ecommerce.api.controllers.sales.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.request.customer.CustomerRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.CreateMyCustomerService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/customers")
@Tag(name = "Clientes")
public class CreateMyCustomerController {

    private final CreateMyCustomerService createMyCustomerService;

    public CreateMyCustomerController(CreateMyCustomerService createMyCustomerService) {
        this.createMyCustomerService = createMyCustomerService;
    }

    @PostMapping("/me")
    public ResponseEntity<ResponseBase<CustomerResponse>> create(@RequestBody CustomerRequest request) {
        ResponseBase<CustomerResponse> response = createMyCustomerService.create(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}