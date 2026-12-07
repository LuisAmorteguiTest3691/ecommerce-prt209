package com.thomasgreg.ecommerce.api.validation.promotions.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.promotions.dtos.request.period.DiscountPeriodRequest;
import org.springframework.stereotype.Component;

@Component
public class DiscountPeriodRequestValidation extends AbstractValidator<DiscountPeriodRequest> {

    public DiscountPeriodRequestValidation() {
        super(DiscountPeriodRequest.class, ValidatorBuilder.<DiscountPeriodRequest>of()
                ._string(DiscountPeriodRequest::name, "name", rule -> rule
                        .notBlank().message("El campo Nombre es obligatorio.")
                        .lessThanOrEqual(100).message("El campo Nombre debe tener máximo 100 caracteres."))
                ._object(DiscountPeriodRequest::startAt, "startAt", rule -> rule
                        .notNull().message("El campo Fecha inicial es obligatorio."))
                ._object(DiscountPeriodRequest::endAt, "endAt", rule -> rule
                        .notNull().message("El campo Fecha final es obligatorio."))
                .constraintOnTarget(request -> request.startAt() == null || request.endAt() == null
                                || request.endAt().isAfter(request.startAt()),
                        "endAt", "endAt.after",
                        "El campo Fecha final debe ser posterior a la Fecha inicial.")
                .build());
    }
}