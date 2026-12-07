package com.thomasgreg.ecommerce.application.security.dtos.request;

public record UserRequest(String userName, String email, String password, String passwordConfirm) {
}