package com.thomasgreg.ecommerce.application.promotions.strategies;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RandomOrderDiscountStrategyTest {

    private final RandomOrderDiscountStrategy strategy = new RandomOrderDiscountStrategy();

    @Test
    void getCode_returnsRandomOrder() {
        assertThat(strategy.getCode()).isEqualTo(DiscountType.RANDOM_ORDER);
    }

    @Test
    void isApplicable_whenOrderIsRandomAndThereIsAnActivePeriod_returnsTrue() {
        DiscountContext context = new DiscountContext(order(true), new DiscountPeriod(), 0, 5);

        assertThat(strategy.isApplicable(context)).isTrue();
    }

    @Test
    void isApplicable_whenOrderIsNotRandom_returnsFalse() {
        DiscountContext context = new DiscountContext(order(false), new DiscountPeriod(), 0, 5);

        assertThat(strategy.isApplicable(context)).isFalse();
    }

    @Test
    void isApplicable_whenThereIsNoActivePeriod_returnsFalse() {
        DiscountContext context = new DiscountContext(order(true), null, 0, 5);

        assertThat(strategy.isApplicable(context)).isFalse();
    }

    private Order order(boolean randomOrder) {
        Order order = new Order();
        order.setRandomOrder(randomOrder);
        return order;
    }
}
