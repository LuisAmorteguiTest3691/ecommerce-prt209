package com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories;

import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.DocumentTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentTypeJpaRepository extends JpaRepository<DocumentTypeJpaEntity, Integer> {
}
