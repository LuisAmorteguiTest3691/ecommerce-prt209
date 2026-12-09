package com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, Long> {
}
