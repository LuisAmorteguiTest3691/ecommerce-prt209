package com.thomasgreg.ecommerce.infrastructure.persistence.sales.repositories;

import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories.CustomerJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers.CustomerMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CustomerRepositoryImpl extends BaseRepositoryImpl<Customer, CustomerJpaEntity, Integer>
        implements CustomerRepository {

    private final CustomerJpaRepository customerJpaRepository;

    public CustomerRepositoryImpl(CustomerJpaRepository customerJpaRepository, CustomerMapper mapper) {
        super(customerJpaRepository, mapper);
        this.customerJpaRepository = customerJpaRepository;
    }

    @Override
    public Optional<Customer> findByUserId(Integer userId) {
        return customerJpaRepository.findByUser_Id(userId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByDocument(Integer documentTypeId, String documentNumber) {
        return customerJpaRepository.existsByDocumentType_IdAndDocumentNumber(documentTypeId, documentNumber);
    }
}
