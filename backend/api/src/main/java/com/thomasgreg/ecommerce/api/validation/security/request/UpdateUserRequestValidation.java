package com.thomasgreg.ecommerce.api.validation.security.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.security.dtos.request.user.UpdateUserRequest;
import org.springframework.stereotype.Component;

@Component
public class UpdateUserRequestValidation extends AbstractValidator<UpdateUserRequest> {

    public UpdateUserRequestValidation() {
        super(UpdateUserRequest.class, ValidatorBuilder.<UpdateUserRequest>of()
                ._string(UpdateUserRequest::userName, "userName", rule -> rule
                        .notBlank().message("El campo Usuario es obligatorio.")
                        .lessThanOrEqual(50).message("El campo Usuario debe tener máximo 50 caracteres."))
                ._string(UpdateUserRequest::email, "email", rule -> rule
                        .notBlank().message("El campo Email es obligatorio.")
                        .email().message("El campo Email debe ser una dirección de correo electrónico válida.")
                        .lessThanOrEqual(150).message("El campo Email debe tener máximo 150 caracteres."))
                ._collection(UpdateUserRequest::roles, "roles", rule -> rule
                        .notEmpty().message("Debes asignar al menos un rol."))
                .build());
    }
}
