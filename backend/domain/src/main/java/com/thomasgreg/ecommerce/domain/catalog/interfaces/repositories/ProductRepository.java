package com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.models.ProductFilter;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends BaseRepository<Product, Integer> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    PagedResult<Product> search(ProductFilter filter, int page, int size);

    List<Product> findActive();
}
