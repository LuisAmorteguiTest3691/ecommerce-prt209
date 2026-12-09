package com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, Integer> {
}
