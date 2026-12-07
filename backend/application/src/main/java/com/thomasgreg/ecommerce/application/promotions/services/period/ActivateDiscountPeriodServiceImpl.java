package com.thomasgreg.ecommerce.application.promotions.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.ActivateDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;

import java.util.Optional;

public class ActivateDiscountPeriodServiceImpl implements ActivateDiscountPeriodService {

    private final DiscountPeriodRepository discountPeriodRepository;

    public ActivateDiscountPeriodServiceImpl(DiscountPeriodRepository discountPeriodRepository) {
        this.discountPeriodRepository = discountPeriodRepository;
    }

    @Override
    public ResponseBase<DiscountPeriodResponse> activate(Integer id) {
        Optional<DiscountPeriod> found = discountPeriodRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El periodo de descuento no existe", 404);
        }

        DiscountPeriod period = found.get();
        if (discountPeriodRepository.existsOverlapping(period.getStartAt(), period.getEndAt(), id)) {
            return ResponseBase.fail("Ya existe un periodo de descuento activo que se cruza con esas fechas", 400);
        }

        period.activate();
        discountPeriodRepository.update(period);

        return ResponseBase.ok(DiscountPeriodResponse.from(period), "Periodo de descuento activado exitosamente");
    }
}