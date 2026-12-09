package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.repositories;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.QDiscountPeriodJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories.DiscountPeriodJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers.DiscountPeriodMapper;

import java.time.LocalDateTime;
import java.util.Optional;

public class DiscountPeriodRepositoryImpl extends BaseRepositoryImpl<DiscountPeriod, DiscountPeriodJpaEntity, Integer>
        implements DiscountPeriodRepository {

    private static final QDiscountPeriodJpaEntity period = QDiscountPeriodJpaEntity.discountPeriodJpaEntity;

    public DiscountPeriodRepositoryImpl(DiscountPeriodJpaRepository discountPeriodJpaRepository,
                                        DiscountPeriodMapper mapper, JPAQueryFactory queryFactory) {
        super(discountPeriodJpaRepository, mapper, queryFactory);
    }

    @Override
    public Optional<DiscountPeriod> findActiveAt(LocalDateTime moment) {
        return toDomainOptional(queryFactory
                .selectFrom(period)
                .where(period.active.isTrue(),
                        period.startAt.loe(moment),
                        period.endAt.gt(moment))
                .orderBy(period.startAt.desc())
                .fetchFirst());
    }

    @Override
    public boolean existsOverlapping(LocalDateTime startAt, LocalDateTime endAt, Integer excludeId) {
        return queryFactory
                .selectOne()
                .from(period)
                .where(period.active.isTrue(),
                        period.startAt.lt(endAt),
                        period.endAt.gt(startAt),
                        excludeId == null ? null : period.id.ne(excludeId))
                .fetchFirst() != null;
    }
}
