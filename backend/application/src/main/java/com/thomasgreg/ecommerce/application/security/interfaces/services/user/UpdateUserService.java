package com.thomasgreg.ecommerce.application.security.interfaces.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.request.user.UpdateUserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface UpdateUserService {

    ResponseBase<UserResponse> update(Integer id, UpdateUserRequest request);
}
