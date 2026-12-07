package com.thomasgreg.ecommerce.application.catalog.services.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductSearchRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.GetProductsService;
import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.catalog.models.ProductFilter;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;

public class GetProductsServiceImpl implements GetProductsService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepository;

    public GetProductsServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ResponseBase<PagedResponse<ProductResponse>> search(ProductSearchRequest request) {
        int page = request.page() == null || request.page() < 0 ? 0 : request.page();
        int size = request.size() == null || request.size() <= 0 ? DEFAULT_PAGE_SIZE : Math.min(request.size(), MAX_PAGE_SIZE);

        ProductFilter filter = new ProductFilter(
                request.name(),
                request.sku(),
                request.categoryId(),
                request.minPrice(),
                request.maxPrice(),
                request.active());

        PagedResult<Product> result = productRepository.search(filter, page, size);

        return ResponseBase.ok(PagedResponse.from(result, ProductResponse::from));
    }
}