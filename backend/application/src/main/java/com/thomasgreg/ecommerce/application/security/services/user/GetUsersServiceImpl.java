package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.GetUsersService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;

import java.util.List;

public class GetUsersServiceImpl implements GetUsersService {

    private final UserRepository userRepository;

    public GetUsersServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public ResponseBase<List<UserResponse>> getAll() {
        return ResponseBase.ok(userRepository.getAll().stream().map(UserResponse::from).toList());
    }
}
