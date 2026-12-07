package com.thomasgreg.ecommerce.api.validation.security.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.security.dtos.request.UserRequest;
import org.springframework.stereotype.Component;

@Component
public class UserRequestValidation extends AbstractValidator<UserRequest> {

    public UserRequestValidation() {
        super(UserRequest.class, ValidatorBuilder.<UserRequest>of()
                ._string(UserRequest::userName, "userName", rule -> rule
                        .notBlank().message("El campo Usuario es obligatorio.")
                        .lessThanOrEqual(50).message("El campo Usuario debe tener máximo 50 caracteres."))
                ._string(UserRequest::email, "email", rule -> rule
                        .notBlank().message("El campo Email es obligatorio.")
                        .email().message("El campo Email debe ser una dirección de correo electrónico válida.")
                        .lessThanOrEqual(150).message("El campo Email debe tener máximo 150 caracteres."))
                ._string(UserRequest::password, "password", rule -> rule
                        .notBlank().message("El campo Password es obligatorio.")
                        .greaterThanOrEqual(8).message("El campo Password debe tener al menos 8 caracteres.")
                        .pattern(".*[^a-zA-Z0-9].*").message("El campo Password debe contener al menos un carácter especial."))
                ._string(UserRequest::passwordConfirm, "passwordConfirm", rule -> rule
                        .notBlank().message("El campo Confirmar Password es obligatorio."))
                .constraintOnTarget(request -> request.passwordConfirm() == null
                                || request.passwordConfirm().equals(request.password()),
                        "passwordConfirm", "passwordConfirm.equal",
                        "El campo Confirmar Password debe coincidir con el campo Password.")
                .build());
    }
}