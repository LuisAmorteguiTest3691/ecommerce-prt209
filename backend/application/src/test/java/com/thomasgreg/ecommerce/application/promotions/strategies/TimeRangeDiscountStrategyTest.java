package com.thomasgreg.ecommerce.application.promotions.strategies;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TimeRangeDiscountStrategyTest {

    private final TimeRangeDiscountStrategy strategy = new TimeRangeDiscountStrategy();

    @Test
    void getCode_returnsTimeRange() {
        assertThat(strategy.getCode()).isEqualTo(DiscountType.TIME_RANGE);
    }

    @Test
    void isApplicable_whenThereIsAnActivePeriod_returnsTrue() {
        DiscountContext context = new DiscountContext(new Order(), new DiscountPeriod(), 0, 5);

        assertThat(strategy.isApplicable(context)).isTrue();
    }

    @Test
    void isApplicable_whenThereIsNoActivePeriod_returnsFalse() {
        DiscountContext context = new DiscountContext(new Order(), null, 0, 5);

        assertThat(strategy.isApplicable(context)).isFalse();
    }
}
