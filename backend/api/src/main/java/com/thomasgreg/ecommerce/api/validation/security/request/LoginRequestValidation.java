package com.thomasgreg.ecommerce.api.validation.security.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.security.dtos.request.LoginRequest;
import org.springframework.stereotype.Component;

@Component
public class LoginRequestValidation extends AbstractValidator<LoginRequest> {

    public LoginRequestValidation() {
        super(LoginRequest.class, ValidatorBuilder.<LoginRequest>of()
                ._string(LoginRequest::email, "email", rule -> rule
                        .notBlank().message("El campo Email es obligatorio.")
                        .email().message("El campo Email debe ser una dirección de correo electrónico válida."))
                ._string(LoginRequest::password, "password", rule -> rule
                        .notBlank().message("El campo Password es obligatorio.")
                        .greaterThanOrEqual(8).message("El campo Password debe tener al menos 8 caracteres."))
                .build());
    }
}