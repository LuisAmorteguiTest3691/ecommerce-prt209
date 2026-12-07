package com.thomasgreg.ecommerce.application.security.interfaces.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface DeactivateUserService {

    ResponseBase<UserResponse> deactivate(Integer id);
}
