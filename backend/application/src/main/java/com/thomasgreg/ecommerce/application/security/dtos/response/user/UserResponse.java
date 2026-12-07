package com.thomasgreg.ecommerce.application.security.dtos.response.user;

import com.thomasgreg.ecommerce.domain.security.entities.User;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

public record UserResponse(
        Integer id,
        String userName,
        String email,
        boolean active,
        List<String> roles,
        OffsetDateTime lastLoginAt,
        OffsetDateTime lockoutEndAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.isActive(),
                user.getUserRoles().stream()
                        .map(userRole -> userRole.getRole().getCode())
                        .sorted()
                        .toList(),
                toUtc(user.getLastLoginAt()),
                toUtc(user.getLockoutEndAt()));
    }

    private static OffsetDateTime toUtc(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
