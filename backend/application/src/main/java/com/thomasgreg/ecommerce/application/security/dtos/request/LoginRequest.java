package com.thomasgreg.ecommerce.application.security.dtos.request;

public record LoginRequest(String email, String password) {
}