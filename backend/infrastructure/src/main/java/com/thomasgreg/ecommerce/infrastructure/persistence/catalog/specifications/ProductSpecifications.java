package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.specifications;

import com.thomasgreg.ecommerce.domain.catalog.models.ProductFilter;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.CategoryJpaEntity_;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity_;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<ProductJpaEntity> fromFilter(ProductFilter filter) {
        return (root, query, builder) -> {
            if (filter == null) {
                return builder.conjunction();
            }
            List<Predicate> predicates = new ArrayList<>();
            if (filter.name() != null && !filter.name().isBlank()) {
                predicates.add(builder.like(builder.lower(root.get(ProductJpaEntity_.name)),
                        "%" + filter.name().trim().toLowerCase(Locale.ROOT) + "%"));
            }
            if (filter.sku() != null && !filter.sku().isBlank()) {
                predicates.add(builder.equal(root.get(ProductJpaEntity_.sku), filter.sku().trim()));
            }
            if (filter.categoryId() != null) {
                predicates.add(builder.equal(
                        root.get(ProductJpaEntity_.category).get(CategoryJpaEntity_.id), filter.categoryId()));
            }
            if (filter.minPrice() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get(ProductJpaEntity_.price), filter.minPrice()));
            }
            if (filter.maxPrice() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get(ProductJpaEntity_.price), filter.maxPrice()));
            }
            if (filter.active() != null) {
                predicates.add(builder.equal(root.get(ProductJpaEntity_.active), filter.active()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
