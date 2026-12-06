package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Ítem de una orden. Sus datos son inmutables: el precio es una foto histórica.
 */
public class OrderItem extends EntityBase<Long> {

    private Long orderId;
    private final Integer productId;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;

    // ---------- Navegación ----------
    private Order order;
    private Product product;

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

    public Long getOrderId() {
        return orderId;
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

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
        this.orderId = order != null ? order.getId() : null;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
