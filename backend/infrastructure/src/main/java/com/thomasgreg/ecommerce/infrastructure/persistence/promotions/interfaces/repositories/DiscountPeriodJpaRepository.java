package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DiscountPeriodJpaRepository extends JpaRepository<DiscountPeriodJpaEntity, Integer>,
        JpaSpecificationExecutor<DiscountPeriodJpaEntity> {
}
