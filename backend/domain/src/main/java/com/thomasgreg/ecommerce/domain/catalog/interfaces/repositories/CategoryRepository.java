package com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;

import java.util.Optional;

public interface CategoryRepository extends BaseRepository<Category, Integer> {

    Optional<Category> findByCode(String code);

    boolean existsByCode(String code);
}
