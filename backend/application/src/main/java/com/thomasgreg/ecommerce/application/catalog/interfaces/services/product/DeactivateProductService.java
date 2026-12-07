package com.thomasgreg.ecommerce.application.catalog.interfaces.services.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface DeactivateProductService {

    ResponseBase<ProductResponse> deactivate(Integer id);
}