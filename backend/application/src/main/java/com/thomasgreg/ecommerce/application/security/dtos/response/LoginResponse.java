package com.thomasgreg.ecommerce.application.security.dtos.response;

import java.util.List;

public record LoginResponse(
        String token,
        String email,
        String userName,
        Integer userId,
        List<String> roles
) {
}
