package com.thomasgreg.ecommerce.api.validation.security.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.security.dtos.request.user.CreateUserRequest;
import org.springframework.stereotype.Component;

@Component
public class CreateUserRequestValidation extends AbstractValidator<CreateUserRequest> {

    public CreateUserRequestValidation() {
        super(CreateUserRequest.class, ValidatorBuilder.<CreateUserRequest>of()
                ._string(CreateUserRequest::userName, "userName", rule -> rule
                        .notBlank().message("El campo Usuario es obligatorio.")
                        .lessThanOrEqual(50).message("El campo Usuario debe tener máximo 50 caracteres."))
                ._string(CreateUserRequest::email, "email", rule -> rule
                        .notBlank().message("El campo Email es obligatorio.")
                        .email().message("El campo Email debe ser una dirección de correo electrónico válida.")
                        .lessThanOrEqual(150).message("El campo Email debe tener máximo 150 caracteres."))
                ._string(CreateUserRequest::password, "password", rule -> rule
                        .notBlank().message("El campo Password es obligatorio.")
                        .greaterThanOrEqual(8).message("El campo Password debe tener al menos 8 caracteres.")
                        .pattern(".*[^a-zA-Z0-9].*").message("El campo Password debe contener al menos un carácter especial."))
                ._collection(CreateUserRequest::roles, "roles", rule -> rule
                        .notEmpty().message("Debes asignar al menos un rol."))
                .build());
    }
}
