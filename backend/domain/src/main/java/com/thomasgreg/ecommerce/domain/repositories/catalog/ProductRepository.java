package com.thomasgreg.ecommerce.domain.repositories.catalog;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.catalog.Product;
import com.thomasgreg.ecommerce.domain.models.PagedResult;
import com.thomasgreg.ecommerce.domain.models.ProductFilter;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends BaseRepository<Product, Integer> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    PagedResult<Product> search(ProductFilter filter, int page, int size);

    List<Product> findActive();
}