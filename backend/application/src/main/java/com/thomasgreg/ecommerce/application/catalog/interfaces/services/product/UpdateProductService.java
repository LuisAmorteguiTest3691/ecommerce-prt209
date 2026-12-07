package com.thomasgreg.ecommerce.application.catalog.interfaces.services.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface UpdateProductService {

    ResponseBase<ProductResponse> update(Integer id, ProductRequest request);
}