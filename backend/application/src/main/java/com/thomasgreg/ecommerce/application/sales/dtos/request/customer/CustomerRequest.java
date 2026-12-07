package com.thomasgreg.ecommerce.application.sales.dtos.request.customer;

public record CustomerRequest(
        Integer documentTypeId,
        String documentNumber,
        String firstName,
        String lastName,
        String phone,
        String address
) {
}