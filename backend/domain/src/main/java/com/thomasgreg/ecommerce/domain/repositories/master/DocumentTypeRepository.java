package com.thomasgreg.ecommerce.domain.repositories.master;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.master.DocumentType;

import java.util.Optional;

public interface DocumentTypeRepository extends BaseRepository<DocumentType, Integer> {

    Optional<DocumentType> findByCode(String code);
}