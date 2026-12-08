package com.thomasgreg.ecommerce.application.catalog.services.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.UpdateProductService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.Locale;
import java.util.Optional;

public class UpdateProductServiceImpl implements UpdateProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public UpdateProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseBase<ProductResponse> update(Integer id, ProductRequest request) {
        Optional<Product> found = productRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El producto no existe", 404);
        }

        Product product = found.get();
        String sku = request.sku().trim().toUpperCase(Locale.ROOT);

        if (!sku.equals(product.getSku()) && productRepository.existsBySku(sku)) {
            return ResponseBase.fail("Ya existe un producto con el SKU " + sku, 400);
        }

        Optional<Category> category = categoryRepository.getById(request.categoryId());
        if (category.isEmpty()) {
            return ResponseBase.fail("La categoría no existe", 400);
        }
        if (!category.get().isActive() && !request.categoryId().equals(product.getCategoryId())) {
            return ResponseBase.fail("La categoría está inactiva", 400);
        }

        product.setSku(sku);
        product.setCategoryId(request.categoryId());
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.changePrice(request.price());

        productRepository.update(product);

        return ResponseBase.ok(ProductResponse.from(product), "Producto actualizado exitosamente");
    }
}