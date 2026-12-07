package com.thomasgreg.ecommerce.application.promotions.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.DeactivateDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;

import java.util.Optional;

public class DeactivateDiscountPeriodServiceImpl implements DeactivateDiscountPeriodService {

    private final DiscountPeriodRepository discountPeriodRepository;

    public DeactivateDiscountPeriodServiceImpl(DiscountPeriodRepository discountPeriodRepository) {
        this.discountPeriodRepository = discountPeriodRepository;
    }

    @Override
    public ResponseBase<DiscountPeriodResponse> deactivate(Integer id) {
        Optional<DiscountPeriod> found = discountPeriodRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El periodo de descuento no existe", 404);
        }

        DiscountPeriod period = found.get();
        period.deactivate();
        discountPeriodRepository.update(period);

        return ResponseBase.ok(DiscountPeriodResponse.from(period), "Periodo de descuento desactivado exitosamente");
    }
}