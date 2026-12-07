package com.thomasgreg.ecommerce.api.controllers.security.role;

import com.thomasgreg.ecommerce.application.security.dtos.response.role.RoleResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.role.GetRolesService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/security/roles")
@Tag(name = "Usuarios")
public class GetRolesController {

    private final GetRolesService getRolesService;

    public GetRolesController(GetRolesService getRolesService) {
        this.getRolesService = getRolesService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<List<RoleResponse>>> getAll() {
        ResponseBase<List<RoleResponse>> response = getRolesService.getAll();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
