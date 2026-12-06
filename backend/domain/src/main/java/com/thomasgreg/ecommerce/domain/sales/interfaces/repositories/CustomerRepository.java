package com.thomasgreg.ecommerce.domain.sales.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;

import java.util.Optional;

public interface CustomerRepository extends BaseRepository<Customer, Integer> {

    Optional<Customer> findByUserId(Integer userId);

    boolean existsByDocument(Integer documentTypeId, String documentNumber);
}
