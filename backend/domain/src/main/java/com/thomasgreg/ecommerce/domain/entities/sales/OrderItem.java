package com.thomasgreg.ecommerce.domain.entities.sales;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class OrderItem extends EntityBase<Long> {

    private final Integer productId;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;

    public OrderItem(Integer productId, int quantity, BigDecimal unitPrice) {
        if (productId == null) {
            throw new BusinessException("El producto es obligatorio");
        }
        if (quantity <= 0) {
            throw new BusinessException("La cantidad debe ser mayor a cero");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("El precio unitario no puede ser negativo");
        }
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Integer getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}