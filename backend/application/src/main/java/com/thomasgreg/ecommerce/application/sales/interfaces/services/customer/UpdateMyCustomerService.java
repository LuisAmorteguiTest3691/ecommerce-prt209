package com.thomasgreg.ecommerce.application.sales.interfaces.services.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.request.customer.CustomerRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface UpdateMyCustomerService {

    ResponseBase<CustomerResponse> update(CustomerRequest request);
}