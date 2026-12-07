package com.thomasgreg.ecommerce.application.promotions.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.request.period.DiscountPeriodRequest;
import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.CreateDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class CreateDiscountPeriodServiceImpl implements CreateDiscountPeriodService {

    private final DiscountPeriodRepository discountPeriodRepository;

    public CreateDiscountPeriodServiceImpl(DiscountPeriodRepository discountPeriodRepository) {
        this.discountPeriodRepository = discountPeriodRepository;
    }

    @Override
    public ResponseBase<DiscountPeriodResponse> create(DiscountPeriodRequest request) {
        LocalDateTime startAt = request.startAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
        LocalDateTime endAt = request.endAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();

        if (discountPeriodRepository.existsOverlapping(startAt, endAt, null)) {
            return ResponseBase.fail("Ya existe un periodo de descuento activo que se cruza con esas fechas", 400);
        }

        DiscountPeriod period = new DiscountPeriod();
        period.setName(request.name().trim());
        period.changeRange(startAt, endAt);

        DiscountPeriod saved = discountPeriodRepository.add(period);

        return new ResponseBase<>("Periodo de descuento creado exitosamente", 201,
                DiscountPeriodResponse.from(saved), true);
    }
}