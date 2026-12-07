package com.thomasgreg.ecommerce.application.security.interfaces.services.role;

import com.thomasgreg.ecommerce.application.security.dtos.response.role.RoleResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetRolesService {

    ResponseBase<List<RoleResponse>> getAll();
}
