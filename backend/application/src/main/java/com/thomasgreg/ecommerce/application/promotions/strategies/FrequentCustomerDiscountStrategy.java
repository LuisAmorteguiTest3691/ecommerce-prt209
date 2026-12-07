package com.thomasgreg.ecommerce.application.promotions.strategies;

import com.thomasgreg.ecommerce.application.promotions.interfaces.strategies.DiscountStrategy;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;

public class FrequentCustomerDiscountStrategy implements DiscountStrategy {

    @Override
    public String getCode() {
        return DiscountType.FREQUENT_CUSTOMER;
    }

    @Override
    public boolean isApplicable(DiscountContext context) {
        return context.paidOrders() >= context.frequentCustomerMinOrders();
    }
}
