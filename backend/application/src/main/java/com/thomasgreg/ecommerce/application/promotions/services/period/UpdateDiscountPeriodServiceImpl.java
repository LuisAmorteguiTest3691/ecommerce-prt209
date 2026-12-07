package com.thomasgreg.ecommerce.application.promotions.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.request.period.DiscountPeriodRequest;
import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.UpdateDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

public class UpdateDiscountPeriodServiceImpl implements UpdateDiscountPeriodService {

    private final DiscountPeriodRepository discountPeriodRepository;

    public UpdateDiscountPeriodServiceImpl(DiscountPeriodRepository discountPeriodRepository) {
        this.discountPeriodRepository = discountPeriodRepository;
    }

    @Override
    public ResponseBase<DiscountPeriodResponse> update(Integer id, DiscountPeriodRequest request) {
        Optional<DiscountPeriod> found = discountPeriodRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El periodo de descuento no existe", 404);
        }

        DiscountPeriod period = found.get();
        LocalDateTime startAt = request.startAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
        LocalDateTime endAt = request.endAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();

        if (period.isActive() && discountPeriodRepository.existsOverlapping(startAt, endAt, id)) {
            return ResponseBase.fail("Ya existe un periodo de descuento activo que se cruza con esas fechas", 400);
        }

        period.setName(request.name().trim());
        period.changeRange(startAt, endAt);

        discountPeriodRepository.update(period);

        return ResponseBase.ok(DiscountPeriodResponse.from(period), "Periodo de descuento actualizado exitosamente");
    }
}