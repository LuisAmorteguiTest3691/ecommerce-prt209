package com.thomasgreg.ecommerce.domain.inventory.entities;

import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventoryTest {

    @Test
    void increase_addsQuantity() {
        Inventory inventory = new Inventory();

        inventory.increase(10);

        assertThat(inventory.getQuantity()).isEqualTo(10);
    }

    @Test
    void decrease_subtractsQuantity() {
        Inventory inventory = new Inventory();
        inventory.increase(10);

        inventory.decrease(4);

        assertThat(inventory.getQuantity()).isEqualTo(6);
    }

    @Test
    void decrease_whenStockIsInsufficient_throwsBusinessException() {
        Inventory inventory = new Inventory();
        inventory.setProductId(7);
        inventory.increase(2);

        assertThatThrownBy(() -> inventory.decrease(3))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Stock insuficiente para el producto 7");
        assertThat(inventory.getQuantity()).isEqualTo(2);
    }

    @Test
    void increase_whenAmountIsNotPositive_throwsBusinessException() {
        Inventory inventory = new Inventory();

        assertThatThrownBy(() -> inventory.increase(0)).isInstanceOf(BusinessException.class);
    }

    @Test
    void adjust_whenQuantityIsNegative_throwsBusinessException() {
        Inventory inventory = new Inventory();

        assertThatThrownBy(() -> inventory.adjust(-1)).isInstanceOf(BusinessException.class);
    }

    @Test
    void isLowStock_whenQuantityIsAtOrBelowMinimum_returnsTrue() {
        Inventory inventory = new Inventory();
        inventory.setMinStock(5);
        inventory.increase(5);

        assertThat(inventory.isLowStock()).isTrue();

        inventory.increase(1);

        assertThat(inventory.isLowStock()).isFalse();
    }

    @Test
    void setMinStock_whenNegative_throwsBusinessException() {
        Inventory inventory = new Inventory();

        assertThatThrownBy(() -> inventory.setMinStock(-1)).isInstanceOf(BusinessException.class);
    }
}
