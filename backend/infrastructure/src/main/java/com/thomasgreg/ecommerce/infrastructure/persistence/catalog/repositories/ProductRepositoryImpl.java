package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.repositories;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.catalog.models.ProductFilter;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.QProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories.ProductJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers.ProductMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ProductRepositoryImpl extends BaseRepositoryImpl<Product, ProductJpaEntity, Integer>
        implements ProductRepository {

    private static final QProductJpaEntity product = QProductJpaEntity.productJpaEntity;

    public ProductRepositoryImpl(ProductJpaRepository productJpaRepository, ProductMapper mapper,
                                 JPAQueryFactory queryFactory) {
        super(productJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return toDomainOptional(queryFactory
                .selectFrom(product)
                .where(product.sku.eq(sku))
                .fetchOne());
    }

    @Override
    public boolean existsBySku(String sku) {
        return queryFactory
                .selectOne()
                .from(product)
                .where(product.sku.eq(sku))
                .fetchFirst() != null;
    }

    @Override
    public PagedResult<Product> search(ProductFilter filter, int page, int size) {
        ProductFilter criteria = filter == null ? new ProductFilter(null, null, null, null, null, null) : filter;
        BooleanExpression[] conditions = {
                nameContains(criteria.name()),
                skuEquals(criteria.sku()),
                categoryEquals(criteria.categoryId()),
                priceFrom(criteria.minPrice()),
                priceUpTo(criteria.maxPrice()),
                activeEquals(criteria.active())
        };

        List<ProductJpaEntity> rows = queryFactory
                .selectFrom(product)
                .where(conditions)
                .orderBy(product.name.asc())
                .offset(offset(page, size))
                .limit(size)
                .fetch();

        Long total = queryFactory
                .select(product.count())
                .from(product)
                .where(conditions)
                .fetchOne();

        return toPagedResult(rows, total, page, size);
    }

    @Override
    public List<Product> findActive() {
        return toDomainList(queryFactory
                .selectFrom(product)
                .where(product.active.isTrue())
                .orderBy(product.name.asc())
                .fetch());
    }

    private BooleanExpression nameContains(String name) {
        return name == null || name.isBlank() ? null : product.name.containsIgnoreCase(name.trim());
    }

    private BooleanExpression skuEquals(String sku) {
        return sku == null || sku.isBlank() ? null : product.sku.eq(sku.trim());
    }

    private BooleanExpression categoryEquals(Integer categoryId) {
        return categoryId == null ? null : product.category.id.eq(categoryId);
    }

    private BooleanExpression priceFrom(BigDecimal minPrice) {
        return minPrice == null ? null : product.price.goe(minPrice);
    }

    private BooleanExpression priceUpTo(BigDecimal maxPrice) {
        return maxPrice == null ? null : product.price.loe(maxPrice);
    }

    private BooleanExpression activeEquals(Boolean active) {
        return active == null ? null : product.active.eq(active);
    }
}
