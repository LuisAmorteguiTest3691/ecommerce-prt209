package com.thomasgreg.ecommerce.api.validation.inventory.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryMovementRequest;
import org.springframework.stereotype.Component;

@Component
public class InventoryMovementRequestValidation extends AbstractValidator<InventoryMovementRequest> {

    public InventoryMovementRequestValidation() {
        super(InventoryMovementRequest.class, ValidatorBuilder.<InventoryMovementRequest>of()
                ._integer(InventoryMovementRequest::productId, "productId", rule -> rule
                        .notNull().message("El campo Producto es obligatorio.")
                        .greaterThan(0).message("El campo Producto no es válido."))
                ._integer(InventoryMovementRequest::quantity, "quantity", rule -> rule
                        .notNull().message("El campo Cantidad es obligatorio.")
                        .greaterThan(0).message("El campo Cantidad debe ser mayor a cero."))
                ._string(InventoryMovementRequest::reason, "reason", rule -> rule
                        .lessThanOrEqual(250).message("El campo Motivo debe tener máximo 250 caracteres."))
                .build());
    }
}