package com.thomasgreg.ecommerce.api.controllers.security.user;

import com.thomasgreg.ecommerce.application.security.dtos.request.user.CreateUserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.CreateUserService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/security/users")
@Tag(name = "Usuarios")
public class CreateUserController {

    private final CreateUserService createUserService;

    public CreateUserController(CreateUserService createUserService) {
        this.createUserService = createUserService;
    }

    @PostMapping
    public ResponseEntity<ResponseBase<UserResponse>> create(@RequestBody CreateUserRequest request) {
        ResponseBase<UserResponse> response = createUserService.create(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
