package com.thomasgreg.ecommerce.domain.reports.models;

import java.math.BigDecimal;

public record FrequentCustomer(
        Integer customerId,
        String fullName,
        String documentNumber,
        long totalOrders,
        BigDecimal totalSpent
) {
}
