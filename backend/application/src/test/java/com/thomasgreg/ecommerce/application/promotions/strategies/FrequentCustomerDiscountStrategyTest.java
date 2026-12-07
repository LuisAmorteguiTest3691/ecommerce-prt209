package com.thomasgreg.ecommerce.application.promotions.strategies;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FrequentCustomerDiscountStrategyTest {

    private final FrequentCustomerDiscountStrategy strategy = new FrequentCustomerDiscountStrategy();

    @Test
    void getCode_returnsFrequentCustomer() {
        assertThat(strategy.getCode()).isEqualTo(DiscountType.FREQUENT_CUSTOMER);
    }

    @Test
    void isApplicable_whenPaidOrdersReachTheMinimum_returnsTrue() {
        DiscountContext context = new DiscountContext(new Order(), null, 5, 5);

        assertThat(strategy.isApplicable(context)).isTrue();
    }

    @Test
    void isApplicable_whenPaidOrdersAreBelowTheMinimum_returnsFalse() {
        DiscountContext context = new DiscountContext(new Order(), null, 4, 5);

        assertThat(strategy.isApplicable(context)).isFalse();
    }
}
