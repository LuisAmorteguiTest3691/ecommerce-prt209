package com.thomasgreg.ecommerce.infrastructure.persistence.audit.specifications;

import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.AuditLogJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities.AuditLogJpaEntity_;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity_;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class AuditLogSpecifications {

    private AuditLogSpecifications() {
    }

    public static Specification<AuditLogJpaEntity> search(String entityName, Integer userId) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (entityName != null && !entityName.isBlank()) {
                predicates.add(builder.equal(root.get(AuditLogJpaEntity_.entityName), entityName));
            }
            if (userId != null) {
                predicates.add(builder.equal(root.get(AuditLogJpaEntity_.user).get(UserJpaEntity_.id), userId));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
