package com.thomasgreg.ecommerce.domain.repositories.sales;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.sales.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends BaseRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByCustomerId(Integer customerId);

    long countPaidOrdersByCustomerId(Integer customerId);
}