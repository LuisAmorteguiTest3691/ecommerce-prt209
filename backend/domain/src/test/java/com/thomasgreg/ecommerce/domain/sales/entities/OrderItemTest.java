package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderItemTest {

    @Test
    void constructor_calculatesLineTotal() {
        OrderItem item = new OrderItem(1, 3, new BigDecimal("19.99"));

        assertThat(item.getLineTotal()).isEqualByComparingTo("59.97");
    }

    @Test
    void constructor_whenQuantityIsZero_throwsBusinessException() {
        assertThatThrownBy(() -> new OrderItem(1, 0, BigDecimal.TEN))
                .isInstanceOf(BusinessException.class)
                .hasMessage("La cantidad debe ser mayor a cero");
    }

    @Test
    void constructor_whenPriceIsNegative_throwsBusinessException() {
        assertThatThrownBy(() -> new OrderItem(1, 1, new BigDecimal("-1")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void constructor_whenProductIsNull_throwsBusinessException() {
        assertThatThrownBy(() -> new OrderItem(null, 1, BigDecimal.TEN))
                .isInstanceOf(BusinessException.class);
    }
}
