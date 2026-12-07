package com.thomasgreg.ecommerce.api.controllers.sales.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.request.customer.CustomerRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.UpdateMyCustomerService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/customers")
@Tag(name = "Clientes")
public class UpdateMyCustomerController {

    private final UpdateMyCustomerService updateMyCustomerService;

    public UpdateMyCustomerController(UpdateMyCustomerService updateMyCustomerService) {
        this.updateMyCustomerService = updateMyCustomerService;
    }

    @PutMapping("/me")
    public ResponseEntity<ResponseBase<CustomerResponse>> update(@RequestBody CustomerRequest request) {
        ResponseBase<CustomerResponse> response = updateMyCustomerService.update(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}