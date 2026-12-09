package com.thomasgreg.ecommerce.infrastructure.persistence.sales.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.QCustomerJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories.CustomerJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers.CustomerMapper;

import java.util.Optional;

public class CustomerRepositoryImpl extends BaseRepositoryImpl<Customer, CustomerJpaEntity, Integer>
        implements CustomerRepository {

    private static final QCustomerJpaEntity customer = QCustomerJpaEntity.customerJpaEntity;

    public CustomerRepositoryImpl(CustomerJpaRepository customerJpaRepository, CustomerMapper mapper,
                                  JPAQueryFactory queryFactory) {
        super(customerJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<Customer> findByUserId(Integer userId) {
        return toDomainOptional(queryFactory
                .selectFrom(customer)
                .where(customer.user.id.eq(userId))
                .fetchOne());
    }

    @Override
    public boolean existsByDocument(Integer documentTypeId, String documentNumber) {
        return queryFactory
                .selectOne()
                .from(customer)
                .where(customer.documentType.id.eq(documentTypeId),
                        customer.documentNumber.eq(documentNumber))
                .fetchFirst() != null;
    }
}
