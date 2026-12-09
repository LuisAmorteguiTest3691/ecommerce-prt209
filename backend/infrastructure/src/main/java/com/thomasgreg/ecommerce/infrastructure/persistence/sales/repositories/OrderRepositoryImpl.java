package com.thomasgreg.ecommerce.infrastructure.persistence.sales.repositories;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderStatus;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.QOrderJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories.OrderJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers.OrderMapper;

import java.util.List;
import java.util.Optional;

public class OrderRepositoryImpl extends BaseRepositoryImpl<Order, OrderJpaEntity, Long> implements OrderRepository {

    private static final QOrderJpaEntity order = QOrderJpaEntity.orderJpaEntity;

    public OrderRepositoryImpl(OrderJpaRepository orderJpaRepository, OrderMapper mapper,
                               JPAQueryFactory queryFactory) {
        super(orderJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<Order> findByOrderNumber(String orderNumber) {
        return toDomainOptional(queryFactory
                .selectFrom(order)
                .where(order.orderNumber.eq(orderNumber))
                .fetchOne());
    }

    @Override
    public List<Order> findByCustomerId(Integer customerId) {
        return toDomainList(queryFactory
                .selectFrom(order)
                .where(order.customer.id.eq(customerId))
                .orderBy(order.orderDate.desc())
                .fetch());
    }

    @Override
    public long countPaidOrdersByCustomerId(Integer customerId) {
        Long total = queryFactory
                .select(order.count())
                .from(order)
                .where(order.customer.id.eq(customerId),
                        order.orderStatus.id.eq(OrderStatus.PAID))
                .fetchOne();
        return total == null ? 0 : total;
    }

    @Override
    public PagedResult<Order> search(Short orderStatusId, int page, int size) {
        BooleanExpression statusEquals = orderStatusId == null ? null : order.orderStatus.id.eq(orderStatusId);

        List<OrderJpaEntity> rows = queryFactory
                .selectFrom(order)
                .where(statusEquals)
                .orderBy(order.orderDate.desc())
                .offset(offset(page, size))
                .limit(size)
                .fetch();

        Long total = queryFactory
                .select(order.count())
                .from(order)
                .where(statusEquals)
                .fetchOne();

        return toPagedResult(rows, total, page, size);
    }
}
