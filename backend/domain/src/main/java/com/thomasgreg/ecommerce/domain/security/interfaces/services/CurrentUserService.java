package com.thomasgreg.ecommerce.domain.security.interfaces.services;

public interface CurrentUserService {

    String getUserName();

    Integer getUserId();
}