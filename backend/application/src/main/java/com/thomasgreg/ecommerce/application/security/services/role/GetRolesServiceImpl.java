package com.thomasgreg.ecommerce.application.security.services.role;

import com.thomasgreg.ecommerce.application.security.dtos.response.role.RoleResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.role.GetRolesService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;

import java.util.Comparator;
import java.util.List;

public class GetRolesServiceImpl implements GetRolesService {

    private final RoleRepository roleRepository;

    public GetRolesServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public ResponseBase<List<RoleResponse>> getAll() {
        List<RoleResponse> roles = roleRepository.getAll().stream()
                .filter(Role::isActive)
                .sorted(Comparator.comparing(Role::getCode))
                .map(RoleResponse::from)
                .toList();

        return ResponseBase.ok(roles);
    }
}
