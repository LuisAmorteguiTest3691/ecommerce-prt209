package com.thomasgreg.ecommerce.infrastructure.externalservices.security.services;

import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class CurrentUserServiceImpl implements CurrentUserService {

    private static final String SYSTEM_USER = "system";

    @Override
    public String getUserName() {
        Jwt jwt = currentToken();
        if (jwt != null) {
            String userName = jwt.getClaimAsString("userName");
            if (userName != null && !userName.isBlank()) {
                return userName;
            }
        }

        return SYSTEM_USER;
    }

    @Override
    public Integer getUserId() {
        Jwt jwt = currentToken();
        if (jwt != null && jwt.getClaim("userId") instanceof Number userId) {
            return userId.intValue();
        }

        return null;
    }

    private Jwt currentToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }

        return null;
    }
}