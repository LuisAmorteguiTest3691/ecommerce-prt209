package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DiscountTypeJpaRepository extends JpaRepository<DiscountTypeJpaEntity, Short> {

    Optional<DiscountTypeJpaEntity> findByCode(String code);

    List<DiscountTypeJpaEntity> findByActiveTrue();
}
