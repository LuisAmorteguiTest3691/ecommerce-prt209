package com.thomasgreg.ecommerce.domain.master.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;

import java.util.Optional;

public interface DocumentTypeRepository extends BaseRepository<DocumentType, Integer> {

    Optional<DocumentType> findByCode(String code);
}
