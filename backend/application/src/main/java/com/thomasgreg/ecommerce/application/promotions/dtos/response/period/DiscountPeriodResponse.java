package com.thomasgreg.ecommerce.application.promotions.dtos.response.period;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public record DiscountPeriodResponse(
        Integer id,
        String name,
        OffsetDateTime startAt,
        OffsetDateTime endAt,
        boolean active
) {

    public static DiscountPeriodResponse from(DiscountPeriod period) {
        return new DiscountPeriodResponse(
                period.getId(),
                period.getName(),
                period.getStartAt().atOffset(ZoneOffset.UTC),
                period.getEndAt().atOffset(ZoneOffset.UTC),
                period.isActive());
    }
}