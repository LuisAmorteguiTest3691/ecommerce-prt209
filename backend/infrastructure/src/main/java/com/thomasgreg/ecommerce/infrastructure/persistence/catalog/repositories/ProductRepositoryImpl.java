package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.repositories;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.catalog.models.ProductFilter;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories.ProductJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers.ProductMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.specifications.ProductSpecifications;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepositoryImpl extends BaseRepositoryImpl<Product, ProductJpaEntity, Integer>
        implements ProductRepository {

    private final ProductJpaRepository productJpaRepository;

    public ProductRepositoryImpl(ProductJpaRepository productJpaRepository, ProductMapper mapper) {
        super(productJpaRepository, mapper);
        this.productJpaRepository = productJpaRepository;
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return productJpaRepository.findBySku(sku).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySku(String sku) {
        return productJpaRepository.existsBySku(sku);
    }

    @Override
    public PagedResult<Product> search(ProductFilter filter, int page, int size) {
        Page<ProductJpaEntity> result = productJpaRepository.findAll(
                ProductSpecifications.fromFilter(filter),
                PageRequest.of(page, size, Sort.sort(ProductJpaEntity.class).by(ProductJpaEntity::getName).ascending()));
        return new PagedResult<>(result.map(mapper::toDomain).getContent(), page, size, result.getTotalElements());
    }

    @Override
    public List<Product> findActive() {
        return toDomainList(productJpaRepository.findByActiveTrueOrderByNameAsc());
    }
}
