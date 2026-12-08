package com.thomasgreg.ecommerce.application.catalog.services.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.CreateProductService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Locale;
import java.util.Optional;

public class CreateProductServiceImpl implements CreateProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public CreateProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<ProductResponse> create(ProductRequest request) {
        String sku = request.sku().trim().toUpperCase(Locale.ROOT);

        if (productRepository.existsBySku(sku)) {
            return ResponseBase.fail("Ya existe un producto con el SKU " + sku, 400);
        }

        Optional<Category> category = categoryRepository.getById(request.categoryId());
        if (category.isEmpty()) {
            return ResponseBase.fail("La categoría no existe", 400);
        }
        if (!category.get().isActive()) {
            return ResponseBase.fail("La categoría está inactiva", 400);
        }

        Product product = new Product();
        product.setSku(sku);
        product.setCategoryId(request.categoryId());
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.changePrice(request.price());

        Product saved = productRepository.add(product);

        return new ResponseBase<>("Producto creado exitosamente", 201, ProductResponse.from(saved), true);
    }
}