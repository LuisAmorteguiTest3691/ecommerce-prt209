package com.thomasgreg.ecommerce.application.promotions.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.GetCurrentDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

public class GetCurrentDiscountPeriodServiceImpl implements GetCurrentDiscountPeriodService {

    private final DiscountPeriodRepository discountPeriodRepository;

    public GetCurrentDiscountPeriodServiceImpl(DiscountPeriodRepository discountPeriodRepository) {
        this.discountPeriodRepository = discountPeriodRepository;
    }

    @Override
    public ResponseBase<DiscountPeriodResponse> getCurrent() {
        Optional<DiscountPeriod> current = discountPeriodRepository.findActiveAt(LocalDateTime.now(ZoneOffset.UTC));
        if (current.isEmpty()) {
            return ResponseBase.ok(null, "No hay un periodo de descuento vigente");
        }

        return ResponseBase.ok(DiscountPeriodResponse.from(current.get()));
    }
}