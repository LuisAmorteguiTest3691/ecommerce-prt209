package com.thomasgreg.ecommerce.domain.repositories.promotions;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.entities.promotions.DiscountPeriod;

import java.time.LocalDateTime;
import java.util.Optional;

public interface DiscountPeriodRepository extends BaseRepository<DiscountPeriod, Integer> {

    Optional<DiscountPeriod> findActiveAt(LocalDateTime moment);

    boolean existsOverlapping(LocalDateTime startAt, LocalDateTime endAt, Integer excludeId);
}