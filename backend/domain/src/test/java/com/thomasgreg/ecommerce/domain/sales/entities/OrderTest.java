package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    @Test
    void addItem_calculatesSubtotalAndTotal() {
        Order order = new Order();

        order.addItem(1, 2, new BigDecimal("100.00"));
        order.addItem(2, 1, new BigDecimal("50.50"));

        assertThat(order.getItems()).hasSize(2);
        assertThat(order.getSubtotal()).isEqualByComparingTo("250.50");
        assertThat(order.getTotal()).isEqualByComparingTo("250.50");
    }

    @Test
    void addItem_whenProductIsRepeated_throwsBusinessException() {
        Order order = new Order();
        order.addItem(1, 1, new BigDecimal("10.00"));

        assertThatThrownBy(() -> order.addItem(1, 2, new BigDecimal("10.00")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("El producto ya está en la orden");
    }

    @Test
    void addItem_afterApplyingDiscounts_throwsBusinessException() {
        Order order = new Order();
        order.addItem(1, 1, new BigDecimal("10.00"));
        order.applyDiscount((short) 1, new BigDecimal("10"));

        assertThatThrownBy(() -> order.addItem(2, 1, new BigDecimal("10.00")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void applyDiscount_calculatesAmountOverSubtotal() {
        Order order = new Order();
        order.addItem(1, 3, new BigDecimal("33.33"));

        order.applyDiscount((short) 1, new BigDecimal("10"));

        assertThat(order.getSubtotal()).isEqualByComparingTo("99.99");
        assertThat(order.getDiscounts().getFirst().getAmount()).isEqualByComparingTo("10.00");
        assertThat(order.getDiscountTotal()).isEqualByComparingTo("10.00");
        assertThat(order.getTotal()).isEqualByComparingTo("89.99");
    }

    @Test
    void applyDiscount_neverMakesTheTotalNegative() {
        Order order = new Order();
        order.addItem(1, 1, new BigDecimal("100.00"));

        order.applyDiscount((short) 1, new BigDecimal("80"));
        order.applyDiscount((short) 2, new BigDecimal("50"));

        assertThat(order.getDiscountTotal()).isEqualByComparingTo("100.00");
        assertThat(order.getTotal()).isEqualByComparingTo("0.00");
    }

    @Test
    void applyDiscount_whenTypeWasAlreadyApplied_throwsBusinessException() {
        Order order = new Order();
        order.addItem(1, 1, new BigDecimal("100.00"));
        order.applyDiscount((short) 1, new BigDecimal("10"));

        assertThatThrownBy(() -> order.applyDiscount((short) 1, new BigDecimal("10")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("El descuento ya fue aplicado a la orden");
    }

    @Test
    void applyDiscount_whenOrderHasNoItems_throwsBusinessException() {
        Order order = new Order();

        assertThatThrownBy(() -> order.applyDiscount((short) 1, new BigDecimal("10")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void pay_changesStatusToPaid() {
        Order order = new Order();
        order.addItem(1, 1, new BigDecimal("10.00"));

        order.pay();

        assertThat(order.isPaid()).isTrue();
        assertThat(order.getOrderStatusId()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void pay_whenOrderIsNotPending_throwsBusinessException() {
        Order order = new Order();
        order.addItem(1, 1, new BigDecimal("10.00"));
        order.cancel();

        assertThatThrownBy(order::pay)
                .isInstanceOf(BusinessException.class)
                .hasMessage("Solo se puede modificar una orden pendiente");
    }

    @Test
    void pay_whenOrderHasNoItems_throwsBusinessException() {
        Order order = new Order();

        assertThatThrownBy(order::pay).isInstanceOf(BusinessException.class);
    }

    @Test
    void cancel_whenAlreadyCancelled_throwsBusinessException() {
        Order order = new Order();
        order.cancel();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(BusinessException.class)
                .hasMessage("La orden ya está cancelada");
    }

    @Test
    void cancel_paidOrder_changesStatusToCancelled() {
        Order order = new Order();
        order.addItem(1, 1, new BigDecimal("10.00"));
        order.pay();

        order.cancel();

        assertThat(order.isCancelled()).isTrue();
    }
}
