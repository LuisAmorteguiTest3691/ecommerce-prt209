package com.thomasgreg.ecommerce.application.sales.services.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.GetMyCustomerService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.util.Optional;

public class GetMyCustomerServiceImpl implements GetMyCustomerService {

    private final CustomerRepository customerRepository;
    private final CurrentUserService currentUserService;

    public GetMyCustomerServiceImpl(CustomerRepository customerRepository, CurrentUserService currentUserService) {
        this.customerRepository = customerRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    public ResponseBase<CustomerResponse> getMine() {
        Integer userId = currentUserService.getUserId();
        if (userId == null) {
            return ResponseBase.fail("No fue posible identificar al usuario", 401);
        }

        Optional<Customer> customer = customerRepository.findByUserId(userId);
        if (customer.isEmpty()) {
            return ResponseBase.fail("Aún no has registrado tus datos de cliente", 404);
        }

        return ResponseBase.ok(CustomerResponse.from(customer.get()));
    }
}
