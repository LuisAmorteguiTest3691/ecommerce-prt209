package com.thomasgreg.ecommerce.application.reports.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.ActiveProductResponse;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetActiveProductsReportService;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetActiveProductsReportServiceImpl implements GetActiveProductsReportService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public GetActiveProductsReportServiceImpl(ProductRepository productRepository,
                                              InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public ResponseBase<List<ActiveProductResponse>> generate() {
        Map<Integer, Integer> stockByProduct = inventoryRepository.getAll().stream()
                .collect(Collectors.toMap(Inventory::getProductId, Inventory::getQuantity));

        List<ActiveProductResponse> products = productRepository.findActive().stream()
                .map(product -> ActiveProductResponse.from(product, stockByProduct.getOrDefault(product.getId(), 0)))
                .toList();

        return ResponseBase.ok(products);
    }
}
