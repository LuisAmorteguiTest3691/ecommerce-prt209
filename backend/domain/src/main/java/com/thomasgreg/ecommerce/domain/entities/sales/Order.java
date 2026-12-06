package com.thomasgreg.ecommerce.domain.entities.sales;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.enums.sales.OrderStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order extends AuditableEntity<Long> {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private String orderNumber;
    private Integer customerId;
    private Integer discountPeriodId;
    private OrderStatus status = OrderStatus.PENDING;
    private LocalDateTime orderDate;
    private boolean randomOrder;
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal discountTotal = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;
    private final List<OrderItem> items = new ArrayList<>();
    private final List<OrderDiscount> discounts = new ArrayList<>();

    public void addItem(Integer productId, int quantity, BigDecimal unitPrice) {
        ensurePending();
        if (!discounts.isEmpty()) {
            throw new BusinessException("Agregue todos los ítems antes de aplicar descuentos");
        }
        boolean alreadyAdded = items.stream().anyMatch(i -> i.getProductId().equals(productId));
        if (alreadyAdded) {
            throw new BusinessException("El producto ya está en la orden");
        }
        items.add(new OrderItem(productId, quantity, unitPrice));
        recalculateTotals();
    }

    public void applyDiscount(Short discountTypeId, BigDecimal percentage) {
        ensurePending();
        if (items.isEmpty()) {
            throw new BusinessException("No se pueden aplicar descuentos a una orden sin ítems");
        }
        boolean alreadyApplied = discounts.stream()
                .anyMatch(d -> d.getDiscountTypeId().equals(discountTypeId));
        if (alreadyApplied) {
            throw new BusinessException("El descuento ya fue aplicado a la orden");
        }
        BigDecimal amount = subtotal.multiply(percentage)
                .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
        discounts.add(new OrderDiscount(discountTypeId, percentage, amount));
        recalculateTotals();
    }


    public void pay() {
        ensurePending();
        if (items.isEmpty()) {
            throw new BusinessException("No se puede pagar una orden sin ítems");
        }
        this.status = OrderStatus.PAID;
    }

    public void cancel() {
        if (status == OrderStatus.CANCELLED) {
            throw new BusinessException("La orden ya está cancelada");
        }
        this.status = OrderStatus.CANCELLED;
    }


    private void ensurePending() {
        if (status != OrderStatus.PENDING) {
            throw new BusinessException("Solo se puede modificar una orden pendiente");
        }
    }

    private void recalculateTotals() {
        this.subtotal = items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discountSum = discounts.stream()
                .map(OrderDiscount::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.discountTotal = discountSum.min(subtotal);
        this.total = subtotal.subtract(discountTotal);
    }

    public void restoreState(OrderStatus status, BigDecimal subtotal,
                             BigDecimal discountTotal, BigDecimal total) {
        this.status = status;
        this.subtotal = subtotal;
        this.discountTotal = discountTotal;
        this.total = total;
    }

    public void restoreItem(OrderItem item) {
        items.add(item);
    }

    public void restoreDiscount(OrderDiscount discount) {
        discounts.add(discount);
    }


    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getDiscountPeriodId() {
        return discountPeriodId;
    }

    public void setDiscountPeriodId(Integer discountPeriodId) {
        this.discountPeriodId = discountPeriodId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public boolean isRandomOrder() {
        return randomOrder;
    }

    public void setRandomOrder(boolean randomOrder) {
        this.randomOrder = randomOrder;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiscountTotal() {
        return discountTotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<OrderDiscount> getDiscounts() {
        return Collections.unmodifiableList(discounts);
    }
}