package com.thomasgreg.ecommerce.api.validation.sales.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.sales.dtos.request.customer.CustomerRequest;
import org.springframework.stereotype.Component;

@Component
public class CustomerRequestValidation extends AbstractValidator<CustomerRequest> {

    public CustomerRequestValidation() {
        super(CustomerRequest.class, ValidatorBuilder.<CustomerRequest>of()
                ._integer(CustomerRequest::documentTypeId, "documentTypeId", rule -> rule
                        .notNull().message("El campo Tipo de documento es obligatorio.")
                        .greaterThan(0).message("El campo Tipo de documento no es válido."))
                ._string(CustomerRequest::documentNumber, "documentNumber", rule -> rule
                        .notBlank().message("El campo Número de documento es obligatorio.")
                        .lessThanOrEqual(20).message("El campo Número de documento debe tener máximo 20 caracteres."))
                ._string(CustomerRequest::firstName, "firstName", rule -> rule
                        .notBlank().message("El campo Nombres es obligatorio.")
                        .lessThanOrEqual(100).message("El campo Nombres debe tener máximo 100 caracteres."))
                ._string(CustomerRequest::lastName, "lastName", rule -> rule
                        .notBlank().message("El campo Apellidos es obligatorio.")
                        .lessThanOrEqual(100).message("El campo Apellidos debe tener máximo 100 caracteres."))
                ._string(CustomerRequest::phone, "phone", rule -> rule
                        .lessThanOrEqual(20).message("El campo Teléfono debe tener máximo 20 caracteres."))
                ._string(CustomerRequest::address, "address", rule -> rule
                        .lessThanOrEqual(250).message("El campo Dirección debe tener máximo 250 caracteres."))
                .build());
    }
}