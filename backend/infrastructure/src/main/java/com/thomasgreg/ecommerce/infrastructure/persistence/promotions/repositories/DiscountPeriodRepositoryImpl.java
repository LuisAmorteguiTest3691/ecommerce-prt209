package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.repositories;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories.DiscountPeriodJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers.DiscountPeriodMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.specifications.DiscountPeriodSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class DiscountPeriodRepositoryImpl extends BaseRepositoryImpl<DiscountPeriod, DiscountPeriodJpaEntity, Integer>
        implements DiscountPeriodRepository {

    private final DiscountPeriodJpaRepository discountPeriodJpaRepository;

    public DiscountPeriodRepositoryImpl(DiscountPeriodJpaRepository discountPeriodJpaRepository,
                                        DiscountPeriodMapper mapper) {
        super(discountPeriodJpaRepository, mapper);
        this.discountPeriodJpaRepository = discountPeriodJpaRepository;
    }

    @Override
    public Optional<DiscountPeriod> findActiveAt(LocalDateTime moment) {
        Sort latestFirst = Sort.sort(DiscountPeriodJpaEntity.class).by(DiscountPeriodJpaEntity::getStartAt).descending();
        return discountPeriodJpaRepository.findAll(DiscountPeriodSpecifications.activeAt(moment), latestFirst)
                .stream()
                .findFirst()
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsOverlapping(LocalDateTime startAt, LocalDateTime endAt, Integer excludeId) {
        return discountPeriodJpaRepository.exists(DiscountPeriodSpecifications.overlapping(startAt, endAt, excludeId));
    }
}
