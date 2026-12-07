package com.thomasgreg.ecommerce.api.validation.inventory.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.inventory.dtos.request.inventory.MinStockRequest;
import org.springframework.stereotype.Component;

@Component
public class MinStockRequestValidation extends AbstractValidator<MinStockRequest> {

    public MinStockRequestValidation() {
        super(MinStockRequest.class, ValidatorBuilder.<MinStockRequest>of()
                ._integer(MinStockRequest::minStock, "minStock", rule -> rule
                        .notNull().message("El campo Stock mínimo es obligatorio.")
                        .greaterThanOrEqual(0).message("El campo Stock mínimo no puede ser negativo."))
                .build());
    }
}