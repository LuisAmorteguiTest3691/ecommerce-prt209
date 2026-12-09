package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountTypeRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.QDiscountTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories.DiscountTypeJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers.DiscountTypeMapper;

import java.util.List;
import java.util.Optional;

public class DiscountTypeRepositoryImpl extends BaseRepositoryImpl<DiscountType, DiscountTypeJpaEntity, Short>
        implements DiscountTypeRepository {

    private static final QDiscountTypeJpaEntity discountType = QDiscountTypeJpaEntity.discountTypeJpaEntity;

    public DiscountTypeRepositoryImpl(DiscountTypeJpaRepository discountTypeJpaRepository, DiscountTypeMapper mapper,
                                      JPAQueryFactory queryFactory) {
        super(discountTypeJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<DiscountType> findByCode(String code) {
        return toDomainOptional(queryFactory
                .selectFrom(discountType)
                .where(discountType.code.eq(code))
                .fetchOne());
    }

    @Override
    public List<DiscountType> findAllActive() {
        return toDomainList(queryFactory
                .selectFrom(discountType)
                .where(discountType.active.isTrue())
                .fetch());
    }
}
