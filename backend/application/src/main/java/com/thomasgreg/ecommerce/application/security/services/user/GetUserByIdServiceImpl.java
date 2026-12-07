package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.GetUserByIdService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;

import java.util.Optional;

public class GetUserByIdServiceImpl implements GetUserByIdService {

    private final UserRepository userRepository;

    public GetUserByIdServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public ResponseBase<UserResponse> getById(Integer id) {
        Optional<User> user = userRepository.getById(id);
        if (user.isEmpty()) {
            return ResponseBase.fail("El usuario no existe", 404);
        }

        return ResponseBase.ok(UserResponse.from(user.get()));
    }
}
