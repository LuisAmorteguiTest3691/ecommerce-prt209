package com.thomasgreg.ecommerce.api.controllers.security.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.GetUsersService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/security/users")
@Tag(name = "Usuarios")
public class GetUsersController {

    private final GetUsersService getUsersService;

    public GetUsersController(GetUsersService getUsersService) {
        this.getUsersService = getUsersService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<List<UserResponse>>> getAll() {
        ResponseBase<List<UserResponse>> response = getUsersService.getAll();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
