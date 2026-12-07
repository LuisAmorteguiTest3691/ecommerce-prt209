package com.thomasgreg.ecommerce.domain.security.interfaces.services;

import com.thomasgreg.ecommerce.domain.security.entities.User;

public interface JwtService {

    String generateToken(User user);
}