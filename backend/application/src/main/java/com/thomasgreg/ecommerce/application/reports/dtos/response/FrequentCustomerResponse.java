package com.thomasgreg.ecommerce.application.reports.dtos.response;

import com.thomasgreg.ecommerce.domain.reports.models.FrequentCustomer;

import java.math.BigDecimal;

public record FrequentCustomerResponse(
        Integer customerId,
        String fullName,
        String documentNumber,
        long totalOrders,
        BigDecimal totalSpent
) {

    public static FrequentCustomerResponse from(FrequentCustomer customer) {
        return new FrequentCustomerResponse(
                customer.customerId(),
                customer.fullName(),
                customer.documentNumber(),
                customer.totalOrders(),
                customer.totalSpent());
    }
}
