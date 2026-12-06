package com.thomasgreg.ecommerce.infrastructure.persistence.reports.repositories;

import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;
import com.thomasgreg.ecommerce.domain.reports.models.FrequentCustomer;
import com.thomasgreg.ecommerce.domain.reports.models.TopSellingProduct;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderStatus;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity_;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity_;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderItemJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderItemJpaEntity_;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderJpaEntity_;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.OrderStatusJpaEntity_;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
@Transactional(readOnly = true)
public class ReportRepositoryImpl implements ReportRepository {

    private final EntityManager entityManager;

    public ReportRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<TopSellingProduct> findTopSellingProducts(int limit) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<TopSellingProduct> query = builder.createQuery(TopSellingProduct.class);
        Root<OrderItemJpaEntity> item = query.from(OrderItemJpaEntity.class);
        Join<OrderItemJpaEntity, OrderJpaEntity> order = item.join(OrderItemJpaEntity_.order);
        Join<OrderItemJpaEntity, ProductJpaEntity> product = item.join(OrderItemJpaEntity_.product);
        Expression<Long> totalQuantity = builder.sumAsLong(item.get(OrderItemJpaEntity_.quantity));
        Expression<BigDecimal> totalAmount = builder.sum(item.get(OrderItemJpaEntity_.lineTotal));

        query.select(builder.construct(TopSellingProduct.class,
                        product.get(ProductJpaEntity_.id),
                        product.get(ProductJpaEntity_.sku),
                        product.get(ProductJpaEntity_.name),
                        totalQuantity,
                        totalAmount))
                .where(builder.equal(order.get(OrderJpaEntity_.orderStatus).get(OrderStatusJpaEntity_.id),
                        OrderStatus.PAID))
                .groupBy(product.get(ProductJpaEntity_.id),
                        product.get(ProductJpaEntity_.sku),
                        product.get(ProductJpaEntity_.name))
                .orderBy(builder.desc(totalQuantity));

        return entityManager.createQuery(query).setMaxResults(limit).getResultList();
    }

    @Override
    public List<FrequentCustomer> findTopFrequentCustomers(int limit) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<FrequentCustomer> query = builder.createQuery(FrequentCustomer.class);
        Root<OrderJpaEntity> order = query.from(OrderJpaEntity.class);
        Join<OrderJpaEntity, CustomerJpaEntity> customer = order.join(OrderJpaEntity_.customer);
        Expression<String> fullName = builder.concat(
                builder.concat(customer.get(CustomerJpaEntity_.firstName), " "),
                customer.get(CustomerJpaEntity_.lastName));
        Expression<Long> totalOrders = builder.count(order);
        Expression<BigDecimal> totalSpent = builder.sum(order.get(OrderJpaEntity_.total));

        query.select(builder.construct(FrequentCustomer.class,
                        customer.get(CustomerJpaEntity_.id),
                        fullName,
                        customer.get(CustomerJpaEntity_.documentNumber),
                        totalOrders,
                        totalSpent))
                .where(builder.equal(order.get(OrderJpaEntity_.orderStatus).get(OrderStatusJpaEntity_.id),
                        OrderStatus.PAID))
                .groupBy(customer.get(CustomerJpaEntity_.id),
                        customer.get(CustomerJpaEntity_.firstName),
                        customer.get(CustomerJpaEntity_.lastName),
                        customer.get(CustomerJpaEntity_.documentNumber))
                .orderBy(builder.desc(totalOrders), builder.desc(totalSpent));

        return entityManager.createQuery(query).setMaxResults(limit).getResultList();
    }
}
