package com.thomasgreg.ecommerce.application.promotions.strategies;

import com.thomasgreg.ecommerce.application.promotions.interfaces.strategies.DiscountStrategy;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;

public class TimeRangeDiscountStrategy implements DiscountStrategy {

    @Override
    public String getCode() {
        return DiscountType.TIME_RANGE;
    }

    @Override
    public boolean isApplicable(DiscountContext context) {
        return context.hasActivePeriod();
    }
}
