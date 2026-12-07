package com.thomasgreg.ecommerce.domain.promotions.entities;

import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiscountPeriodTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 1, 0, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 12, 31, 0, 0);

    @Test
    void isInRange_includesStartAndExcludesEnd() {
        DiscountPeriod period = period();

        assertThat(period.isInRange(START)).isTrue();
        assertThat(period.isInRange(START.plusDays(10))).isTrue();
        assertThat(period.isInRange(END)).isFalse();
        assertThat(period.isInRange(START.minusSeconds(1))).isFalse();
    }

    @Test
    void isInRange_whenPeriodIsInactive_returnsFalse() {
        DiscountPeriod period = period();
        period.deactivate();

        assertThat(period.isInRange(START.plusDays(1))).isFalse();
    }

    @Test
    void changeRange_whenEndIsNotAfterStart_throwsBusinessException() {
        DiscountPeriod period = new DiscountPeriod();

        assertThatThrownBy(() -> period.changeRange(END, START))
                .isInstanceOf(BusinessException.class)
                .hasMessage("La fecha final debe ser posterior a la inicial");
    }

    @Test
    void changeRange_whenDatesAreNull_throwsBusinessException() {
        DiscountPeriod period = new DiscountPeriod();

        assertThatThrownBy(() -> period.changeRange(null, END)).isInstanceOf(BusinessException.class);
    }

    private DiscountPeriod period() {
        DiscountPeriod period = new DiscountPeriod();
        period.changeRange(START, END);
        return period;
    }
}
