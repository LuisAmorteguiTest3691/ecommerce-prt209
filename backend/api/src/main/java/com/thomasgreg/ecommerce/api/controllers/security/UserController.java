package com.thomasgreg.ecommerce.api.controllers.security;

import com.thomasgreg.ecommerce.application.security.dtos.request.LoginRequest;
import com.thomasgreg.ecommerce.application.security.dtos.request.UserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.LoginResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.UserService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/security/user")
@Tag(name = "Seguridad", description = "Registro e inicio de sesión de usuarios")
@SecurityRequirements
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<ResponseBase<Boolean>> signUp(@Valid @RequestBody UserRequest request) {
        ResponseBase<Boolean> response = userService.signUp(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/signin")
    public ResponseEntity<ResponseBase<LoginResponse>> signIn(@Valid @RequestBody LoginRequest request) {
        ResponseBase<LoginResponse> response = userService.signIn(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
