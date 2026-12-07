package com.thomasgreg.ecommerce.application.promotions.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.GetDiscountPeriodsService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;

import java.util.Comparator;
import java.util.List;

public class GetDiscountPeriodsServiceImpl implements GetDiscountPeriodsService {

    private final DiscountPeriodRepository discountPeriodRepository;

    public GetDiscountPeriodsServiceImpl(DiscountPeriodRepository discountPeriodRepository) {
        this.discountPeriodRepository = discountPeriodRepository;
    }

    @Override
    public ResponseBase<List<DiscountPeriodResponse>> getAll() {
        List<DiscountPeriodResponse> periods = discountPeriodRepository.getAll().stream()
                .sorted(Comparator.comparing(DiscountPeriod::getStartAt).reversed())
                .map(DiscountPeriodResponse::from)
                .toList();

        return ResponseBase.ok(periods);
    }
}