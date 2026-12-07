package com.thomasgreg.ecommerce.application.promotions.strategies;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;

public record DiscountContext(
        Order order,
        DiscountPeriod activePeriod,
        long paidOrders,
        int frequentCustomerMinOrders
) {

    public boolean hasActivePeriod() {
        return activePeriod != null;
    }
}
