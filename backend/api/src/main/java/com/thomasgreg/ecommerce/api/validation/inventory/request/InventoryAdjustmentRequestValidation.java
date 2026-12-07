package com.thomasgreg.ecommerce.api.validation.inventory.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryAdjustmentRequest;
import org.springframework.stereotype.Component;

@Component
public class InventoryAdjustmentRequestValidation extends AbstractValidator<InventoryAdjustmentRequest> {

    public InventoryAdjustmentRequestValidation() {
        super(InventoryAdjustmentRequest.class, ValidatorBuilder.<InventoryAdjustmentRequest>of()
                ._integer(InventoryAdjustmentRequest::productId, "productId", rule -> rule
                        .notNull().message("El campo Producto es obligatorio.")
                        .greaterThan(0).message("El campo Producto no es válido."))
                ._integer(InventoryAdjustmentRequest::newQuantity, "newQuantity", rule -> rule
                        .notNull().message("El campo Nueva cantidad es obligatorio.")
                        .greaterThanOrEqual(0).message("El campo Nueva cantidad no puede ser negativo."))
                ._string(InventoryAdjustmentRequest::reason, "reason", rule -> rule
                        .notBlank().message("El campo Motivo es obligatorio.")
                        .lessThanOrEqual(250).message("El campo Motivo debe tener máximo 250 caracteres."))
                .build());
    }
}