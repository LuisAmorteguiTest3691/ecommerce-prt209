package com.thomasgreg.ecommerce.api.controllers.security.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.GetUserByIdService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/security/users")
@Tag(name = "Usuarios")
public class GetUserByIdController {

    private final GetUserByIdService getUserByIdService;

    public GetUserByIdController(GetUserByIdService getUserByIdService) {
        this.getUserByIdService = getUserByIdService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<UserResponse>> getById(@PathVariable Integer id) {
        ResponseBase<UserResponse> response = getUserByIdService.getById(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
