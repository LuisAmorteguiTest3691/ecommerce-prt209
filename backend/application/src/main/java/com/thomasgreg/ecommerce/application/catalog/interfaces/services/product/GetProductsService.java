package com.thomasgreg.ecommerce.application.catalog.interfaces.services.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductSearchRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface GetProductsService {

    ResponseBase<PagedResponse<ProductResponse>> search(ProductSearchRequest request);
}