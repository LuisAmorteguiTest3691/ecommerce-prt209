package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountTypeJpaRepository extends JpaRepository<DiscountTypeJpaEntity, Short> {
}
