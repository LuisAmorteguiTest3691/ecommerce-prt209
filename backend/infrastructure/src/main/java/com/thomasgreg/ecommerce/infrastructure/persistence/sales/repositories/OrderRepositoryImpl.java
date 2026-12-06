package com.thomasgreg.ecommerce.infrastructure.persistence.sales.repositories;

import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderStatus;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories.OrderJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers.OrderMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepositoryImpl extends BaseRepositoryImpl<Order, OrderJpaEntity, Long> implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    public OrderRepositoryImpl(OrderJpaRepository orderJpaRepository, OrderMapper mapper) {
        super(orderJpaRepository, mapper);
        this.orderJpaRepository = orderJpaRepository;
    }

    @Override
    public Optional<Order> findByOrderNumber(String orderNumber) {
        return orderJpaRepository.findByOrderNumber(orderNumber).map(mapper::toDomain);
    }

    @Override
    public List<Order> findByCustomerId(Integer customerId) {
        return toDomainList(orderJpaRepository.findByCustomer_IdOrderByOrderDateDesc(customerId));
    }

    @Override
    public long countPaidOrdersByCustomerId(Integer customerId) {
        return orderJpaRepository.countByCustomer_IdAndOrderStatus_Id(customerId, OrderStatus.PAID);
    }
}
