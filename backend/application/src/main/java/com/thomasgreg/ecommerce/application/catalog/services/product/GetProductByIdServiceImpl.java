package com.thomasgreg.ecommerce.application.catalog.services.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.GetProductByIdService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Optional;

public class GetProductByIdServiceImpl implements GetProductByIdService {

    private final ProductRepository productRepository;

    public GetProductByIdServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ResponseBase<ProductResponse> getById(Integer id) {
        Optional<Product> found = productRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El producto no existe", 404);
        }

        return ResponseBase.ok(ProductResponse.from(found.get()));
    }
}