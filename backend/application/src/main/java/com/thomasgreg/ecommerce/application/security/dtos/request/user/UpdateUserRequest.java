package com.thomasgreg.ecommerce.application.security.dtos.request.user;

import java.util.List;

public record UpdateUserRequest(String userName, String email, List<String> roles) {
}
