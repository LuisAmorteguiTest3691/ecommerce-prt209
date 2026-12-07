package com.thomasgreg.ecommerce.application.security.interfaces.services;

import com.thomasgreg.ecommerce.application.security.dtos.request.LoginRequest;
import com.thomasgreg.ecommerce.application.security.dtos.request.UserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.LoginResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface UserService {

    ResponseBase<LoginResponse> signIn(LoginRequest request);

    ResponseBase<Boolean> signUp(UserRequest request);
}