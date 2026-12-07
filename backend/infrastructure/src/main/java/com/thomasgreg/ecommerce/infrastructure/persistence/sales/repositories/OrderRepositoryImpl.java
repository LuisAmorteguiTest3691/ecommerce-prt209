package com.thomasgreg.ecommerce.infrastructure.persistence.sales.repositories;

import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderStatus;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories.OrderJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers.OrderMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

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

    @Override
    public PagedResult<Order> search(Short orderStatusId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size,
                Sort.sort(OrderJpaEntity.class).by(OrderJpaEntity::getOrderDate).descending());
        Page<OrderJpaEntity> result = orderStatusId == null
                ? orderJpaRepository.findAll(pageRequest)
                : orderJpaRepository.findByOrderStatus_Id(orderStatusId, pageRequest);
        return new PagedResult<>(result.map(mapper::toDomain).getContent(), page, size, result.getTotalElements());
    }
}
