package com.thomasgreg.ecommerce.application.sales.interfaces.services.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface GetMyCustomerService {

    ResponseBase<CustomerResponse> getMine();
}
