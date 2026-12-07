package com.thomasgreg.ecommerce.application.security.dtos.response;

public record LoginResponse(
        String token,
        String email,
        String userName,
        Integer userId
) {
}