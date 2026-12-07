package com.thomasgreg.ecommerce.domain.sales.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends BaseRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByCustomerId(Integer customerId);

    long countPaidOrdersByCustomerId(Integer customerId);

    PagedResult<Order> search(Short orderStatusId, int page, int size);
}
