package com.thomasgreg.ecommerce.application.security.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequest(

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 50, message = "El nombre de usuario debe tener máximo 50 caracteres")
        String userName,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 150, message = "El correo debe tener máximo 150 caracteres")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener mínimo 8 caracteres")
        @Pattern(regexp = ".*[^a-zA-Z0-9].*", message = "La contraseña debe tener al menos un carácter especial")
        String password,

        @NotBlank(message = "La confirmación de la contraseña es obligatoria")
        String passwordConfirm
) {
}