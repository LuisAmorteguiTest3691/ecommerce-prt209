package com.thomasgreg.ecommerce.domain.repositories.catalog;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.catalog.Category;

import java.util.Optional;

public interface CategoryRepository extends BaseRepository<Category, Integer> {

    Optional<Category> findByCode(String code);

    boolean existsByCode(String code);
}