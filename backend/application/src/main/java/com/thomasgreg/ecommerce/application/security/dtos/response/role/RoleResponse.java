package com.thomasgreg.ecommerce.application.security.dtos.response.role;

import com.thomasgreg.ecommerce.domain.security.entities.Role;

public record RoleResponse(Integer id, String code, String name, String description) {

    public static RoleResponse from(Role role) {
        return new RoleResponse(role.getId(), role.getCode(), role.getName(), role.getDescription());
    }
}
