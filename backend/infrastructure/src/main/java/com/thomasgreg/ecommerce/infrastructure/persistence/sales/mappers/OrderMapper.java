package com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers;

import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderDiscount;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderItem;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderDiscountJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderItemJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderStatusJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class OrderMapper implements EntityMapper<Order, OrderJpaEntity> {

    private final EntityManager entityManager;

    public OrderMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Order toDomain(OrderJpaEntity entity) {
        Order order = new Order();
        order.setId(entity.getId());
        order.setOrderNumber(entity.getOrderNumber());
        order.setCustomerId(entity.getCustomer().getId());
        order.setDiscountPeriodId(entity.getDiscountPeriod() == null ? null : entity.getDiscountPeriod().getId());
        order.setOrderDate(entity.getOrderDate());
        order.setRandomOrder(entity.isRandomOrder());
        order.restoreState(entity.getOrderStatus().getId(), entity.getSubtotal(),
                entity.getDiscountTotal(), entity.getTotal());
        entity.getItems().forEach(item -> order.restoreItem(toDomain(item)));
        entity.getDiscounts().forEach(discount -> order.restoreDiscount(toDomain(discount)));
        AuditableMapper.copyAudit(entity, order);
        return order;
    }

    @Override
    public OrderJpaEntity toEntity(Order domain) {
        OrderJpaEntity entity = new OrderJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(Order domain, OrderJpaEntity entity) {
        entity.setOrderNumber(domain.getOrderNumber());
        entity.setCustomer(entityManager.getReference(CustomerJpaEntity.class, domain.getCustomerId()));
        entity.setDiscountPeriod(domain.getDiscountPeriodId() == null ? null
                : entityManager.getReference(DiscountPeriodJpaEntity.class, domain.getDiscountPeriodId()));
        entity.setOrderStatus(entityManager.getReference(OrderStatusJpaEntity.class, domain.getOrderStatusId()));
        entity.setOrderDate(domain.getOrderDate());
        entity.setRandomOrder(domain.isRandomOrder());
        entity.setSubtotal(domain.getSubtotal());
        entity.setDiscountTotal(domain.getDiscountTotal());
        entity.setTotal(domain.getTotal());
        syncItems(domain, entity);
        syncDiscounts(domain, entity);
    }

    private void syncItems(Order domain, OrderJpaEntity entity) {
        Set<Long> keptIds = domain.getItems().stream()
                .map(OrderItem::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        entity.getItems().removeIf(item -> !keptIds.contains(item.getId()));
        domain.getItems().stream()
                .filter(item -> item.getId() == null)
                .forEach(item -> entity.getItems().add(toEntity(item, entity)));
    }

    private void syncDiscounts(Order domain, OrderJpaEntity entity) {
        Set<Long> keptIds = domain.getDiscounts().stream()
                .map(OrderDiscount::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        entity.getDiscounts().removeIf(discount -> !keptIds.contains(discount.getId()));
        domain.getDiscounts().stream()
                .filter(discount -> discount.getId() == null)
                .forEach(discount -> entity.getDiscounts().add(toEntity(discount, entity)));
    }

    private OrderItem toDomain(OrderItemJpaEntity entity) {
        OrderItem item = new OrderItem(entity.getProduct().getId(), entity.getQuantity(), entity.getUnitPrice());
        item.setId(entity.getId());
        return item;
    }

    private OrderDiscount toDomain(OrderDiscountJpaEntity entity) {
        OrderDiscount discount = new OrderDiscount(entity.getDiscountType().getId(),
                entity.getPercentage(), entity.getAmount());
        discount.setId(entity.getId());
        return discount;
    }

    private OrderItemJpaEntity toEntity(OrderItem domain, OrderJpaEntity order) {
        OrderItemJpaEntity entity = new OrderItemJpaEntity();
        entity.setOrder(order);
        entity.setProduct(entityManager.getReference(ProductJpaEntity.class, domain.getProductId()));
        entity.setQuantity(domain.getQuantity());
        entity.setUnitPrice(domain.getUnitPrice());
        entity.setLineTotal(domain.getLineTotal());
        return entity;
    }

    private OrderDiscountJpaEntity toEntity(OrderDiscount domain, OrderJpaEntity order) {
        OrderDiscountJpaEntity entity = new OrderDiscountJpaEntity();
        entity.setOrder(order);
        entity.setDiscountType(entityManager.getReference(DiscountTypeJpaEntity.class, domain.getDiscountTypeId()));
        entity.setPercentage(domain.getPercentage());
        entity.setAmount(domain.getAmount());
        return entity;
    }
}
