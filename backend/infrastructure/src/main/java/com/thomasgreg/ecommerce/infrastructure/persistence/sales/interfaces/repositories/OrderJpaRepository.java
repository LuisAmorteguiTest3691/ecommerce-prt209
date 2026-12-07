package com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, Long> {

    Optional<OrderJpaEntity> findByOrderNumber(String orderNumber);

    List<OrderJpaEntity> findByCustomer_IdOrderByOrderDateDesc(Integer customerId);

    long countByCustomer_IdAndOrderStatus_Id(Integer customerId, Short orderStatusId);

    Page<OrderJpaEntity> findByOrderStatus_Id(Short orderStatusId, Pageable pageable);
}
