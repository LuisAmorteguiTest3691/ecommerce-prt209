package com.thomasgreg.ecommerce.application.promotions.dtos.request.period;

import java.time.OffsetDateTime;

public record DiscountPeriodRequest(String name, OffsetDateTime startAt, OffsetDateTime endAt) {
}