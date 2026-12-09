package com.thomasgreg.ecommerce.infrastructure.persistence.reports.repositories;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;
import com.thomasgreg.ecommerce.domain.reports.models.FrequentCustomer;
import com.thomasgreg.ecommerce.domain.reports.models.TopSellingProduct;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderStatus;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.QProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.QCustomerJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.QOrderItemJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.QOrderJpaEntity;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Transactional(readOnly = true)
public class ReportRepositoryImpl implements ReportRepository {

    private static final QOrderItemJpaEntity item = QOrderItemJpaEntity.orderItemJpaEntity;
    private static final QOrderJpaEntity order = QOrderJpaEntity.orderJpaEntity;
    private static final QProductJpaEntity product = QProductJpaEntity.productJpaEntity;
    private static final QCustomerJpaEntity customer = QCustomerJpaEntity.customerJpaEntity;

    private final JPAQueryFactory queryFactory;

    public ReportRepositoryImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }

    @Override
    public List<TopSellingProduct> findTopSellingProducts(int limit) {
        NumberExpression<Long> totalQuantity = item.quantity.longValue().sumLong();
        NumberExpression<BigDecimal> totalAmount = item.lineTotal.sumBigDecimal();

        return queryFactory
                .select(Projections.constructor(TopSellingProduct.class,
                        product.id,
                        product.sku,
                        product.name,
                        totalQuantity,
                        totalAmount))
                .from(item)
                .innerJoin(item.order, order)
                .innerJoin(item.product, product)
                .where(order.orderStatus.id.eq(OrderStatus.PAID))
                .groupBy(product.id, product.sku, product.name)
                .orderBy(totalQuantity.desc())
                .limit(limit)
                .fetch();
    }

    @Override
    public List<FrequentCustomer> findTopFrequentCustomers(int limit) {
        NumberExpression<Long> totalOrders = order.count();
        NumberExpression<BigDecimal> totalSpent = order.total.sumBigDecimal();

        return queryFactory
                .select(Projections.constructor(FrequentCustomer.class,
                        customer.id,
                        customer.firstName.concat(" ").concat(customer.lastName),
                        customer.documentNumber,
                        totalOrders,
                        totalSpent))
                .from(order)
                .innerJoin(order.customer, customer)
                .where(order.orderStatus.id.eq(OrderStatus.PAID))
                .groupBy(customer.id, customer.firstName, customer.lastName, customer.documentNumber)
                .orderBy(totalOrders.desc(), totalSpent.desc())
                .limit(limit)
                .fetch();
    }
}
