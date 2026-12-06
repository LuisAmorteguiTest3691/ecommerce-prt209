package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.repositories;

import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.CategoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories.CategoryJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers.CategoryMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CategoryRepositoryImpl extends BaseRepositoryImpl<Category, CategoryJpaEntity, Integer>
        implements CategoryRepository {

    private final CategoryJpaRepository categoryJpaRepository;

    public CategoryRepositoryImpl(CategoryJpaRepository categoryJpaRepository, CategoryMapper mapper) {
        super(categoryJpaRepository, mapper);
        this.categoryJpaRepository = categoryJpaRepository;
    }

    @Override
    public Optional<Category> findByCode(String code) {
        return categoryJpaRepository.findByCode(code).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return categoryJpaRepository.existsByCode(code);
    }
}
