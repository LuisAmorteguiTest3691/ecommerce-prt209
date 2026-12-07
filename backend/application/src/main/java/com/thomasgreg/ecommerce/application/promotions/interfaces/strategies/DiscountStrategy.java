package com.thomasgreg.ecommerce.application.promotions.interfaces.strategies;

import com.thomasgreg.ecommerce.application.promotions.strategies.DiscountContext;

public interface DiscountStrategy {

    String getCode();

    boolean isApplicable(DiscountContext context);
}
