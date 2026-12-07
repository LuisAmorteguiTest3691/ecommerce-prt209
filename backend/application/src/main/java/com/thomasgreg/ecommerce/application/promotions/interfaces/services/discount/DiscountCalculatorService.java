package com.thomasgreg.ecommerce.application.promotions.interfaces.services.discount;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;

public interface DiscountCalculatorService {

    void applyDiscounts(Order order, DiscountPeriod activePeriod);
}
