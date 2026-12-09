package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.CategoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.QCategoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories.CategoryJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers.CategoryMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;

import java.util.Optional;

public class CategoryRepositoryImpl extends BaseRepositoryImpl<Category, CategoryJpaEntity, Integer>
        implements CategoryRepository {

    private static final QCategoryJpaEntity category = QCategoryJpaEntity.categoryJpaEntity;

    public CategoryRepositoryImpl(CategoryJpaRepository categoryJpaRepository, CategoryMapper mapper,
                                  JPAQueryFactory queryFactory) {
        super(categoryJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<Category> findByCode(String code) {
        return toDomainOptional(queryFactory
                .selectFrom(category)
                .where(category.code.eq(code))
                .fetchOne());
    }

    @Override
    public boolean existsByCode(String code) {
        return queryFactory
                .selectOne()
                .from(category)
                .where(category.code.eq(code))
                .fetchFirst() != null;
    }
}
