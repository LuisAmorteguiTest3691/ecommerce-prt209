package com.thomasgreg.ecommerce.application.security.dtos.request.user;

import java.util.List;

public record CreateUserRequest(String userName, String email, String password, List<String> roles) {
}
