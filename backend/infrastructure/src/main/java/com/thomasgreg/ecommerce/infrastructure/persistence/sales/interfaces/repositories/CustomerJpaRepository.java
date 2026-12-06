package com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, Integer> {

    Optional<CustomerJpaEntity> findByUser_Id(Integer userId);

    boolean existsByDocumentType_IdAndDocumentNumber(Integer documentTypeId, String documentNumber);
}
