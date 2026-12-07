package com.thomasgreg.ecommerce.api.controllers.security.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.DeactivateUserService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/security/users")
@Tag(name = "Usuarios")
public class DeactivateUserController {

    private final DeactivateUserService deactivateUserService;

    public DeactivateUserController(DeactivateUserService deactivateUserService) {
        this.deactivateUserService = deactivateUserService;
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ResponseBase<UserResponse>> deactivate(@PathVariable Integer id) {
        ResponseBase<UserResponse> response = deactivateUserService.deactivate(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
