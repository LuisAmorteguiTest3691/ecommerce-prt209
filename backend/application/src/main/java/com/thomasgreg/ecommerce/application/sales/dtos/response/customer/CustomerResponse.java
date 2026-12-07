package com.thomasgreg.ecommerce.application.sales.dtos.response.customer;

import com.thomasgreg.ecommerce.domain.sales.entities.Customer;

public record CustomerResponse(
        Integer id,
        Integer userId,
        Integer documentTypeId,
        String documentNumber,
        String firstName,
        String lastName,
        String fullName,
        String phone,
        String address,
        boolean active
) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getUserId(),
                customer.getDocumentTypeId(),
                customer.getDocumentNumber(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getFullName(),
                customer.getPhone(),
                customer.getAddress(),
                customer.isActive());
    }
}