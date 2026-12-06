package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.specifications;

import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity_;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class DiscountPeriodSpecifications {

    private DiscountPeriodSpecifications() {
    }

    public static Specification<DiscountPeriodJpaEntity> activeAt(LocalDateTime moment) {
        return (root, query, builder) -> builder.and(
                builder.isTrue(root.get(DiscountPeriodJpaEntity_.active)),
                builder.lessThanOrEqualTo(root.get(DiscountPeriodJpaEntity_.startAt), moment),
                builder.greaterThan(root.get(DiscountPeriodJpaEntity_.endAt), moment));
    }

    public static Specification<DiscountPeriodJpaEntity> overlapping(LocalDateTime startAt, LocalDateTime endAt,
                                                                     Integer excludeId) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.isTrue(root.get(DiscountPeriodJpaEntity_.active)));
            predicates.add(builder.lessThan(root.get(DiscountPeriodJpaEntity_.startAt), endAt));
            predicates.add(builder.greaterThan(root.get(DiscountPeriodJpaEntity_.endAt), startAt));
            if (excludeId != null) {
                predicates.add(builder.notEqual(root.get(DiscountPeriodJpaEntity_.id), excludeId));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
