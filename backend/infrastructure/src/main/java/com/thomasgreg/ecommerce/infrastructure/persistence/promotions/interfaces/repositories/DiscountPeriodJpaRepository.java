package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountPeriodJpaRepository extends JpaRepository<DiscountPeriodJpaEntity, Integer> {
}
