package com.thomasgreg.ecommerce.domain.promotions.entities;

import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiscountTypeTest {

    @Test
    void changePercentage_acceptsValuesBetweenZeroAndOneHundred() {
        DiscountType discountType = new DiscountType();

        discountType.changePercentage(new BigDecimal("50"));

        assertThat(discountType.getPercentage()).isEqualByComparingTo("50");
    }

    @Test
    void changePercentage_whenGreaterThanOneHundred_throwsBusinessException() {
        DiscountType discountType = new DiscountType();

        assertThatThrownBy(() -> discountType.changePercentage(new BigDecimal("100.01")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void changePercentage_whenNegative_throwsBusinessException() {
        DiscountType discountType = new DiscountType();

        assertThatThrownBy(() -> discountType.changePercentage(new BigDecimal("-1")))
                .isInstanceOf(BusinessException.class);
    }
}
