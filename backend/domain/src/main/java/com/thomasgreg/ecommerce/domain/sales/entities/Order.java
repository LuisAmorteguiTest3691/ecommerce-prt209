package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Raíz del agregado Orden: los ítems y descuentos solo se modifican a través de ella.
 */
public class Order extends AuditableEntity<Long> {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private String orderNumber;
    private Integer customerId;
    private Integer discountPeriodId;
    private Short orderStatusId = OrderStatus.PENDING;
    private LocalDateTime orderDate;
    private boolean randomOrder;
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal discountTotal = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;

    // ---------- Navegación ----------
    private Customer customer;
    private DiscountPeriod discountPeriod;
    private OrderStatus orderStatus;
    private final List<OrderItem> items = new ArrayList<>();
    private final List<OrderDiscount> discounts = new ArrayList<>();
    private List<InventoryMovement> inventoryMovements = new ArrayList<>();

    // ---------- Ítems ----------

    public void addItem(Integer productId, int quantity, BigDecimal unitPrice) {
        ensurePending();
        if (!discounts.isEmpty()) {
            throw new BusinessException("Agregue todos los ítems antes de aplicar descuentos");
        }
        boolean alreadyAdded = items.stream().anyMatch(i -> i.getProductId().equals(productId));
        if (alreadyAdded) {
            throw new BusinessException("El producto ya está en la orden");
        }
        OrderItem item = new OrderItem(productId, quantity, unitPrice);
        item.setOrder(this);
        items.add(item);
        recalculateTotals();
    }

    // ---------- Descuentos ----------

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
        OrderDiscount discount = new OrderDiscount(discountTypeId, percentage, amount);
        discount.setOrder(this);
        discounts.add(discount);
        recalculateTotals();
    }

    // ---------- Estados ----------

    public void pay() {
        ensurePending();
        if (items.isEmpty()) {
            throw new BusinessException("No se puede pagar una orden sin ítems");
        }
        changeStatus(OrderStatus.PAID);
    }

    public void cancel() {
        if (isCancelled()) {
            throw new BusinessException("La orden ya está cancelada");
        }
        changeStatus(OrderStatus.CANCELLED);
    }

    public boolean isPending() {
        return orderStatusId == OrderStatus.PENDING;
    }

    public boolean isPaid() {
        return orderStatusId == OrderStatus.PAID;
    }

    public boolean isCancelled() {
        return orderStatusId == OrderStatus.CANCELLED;
    }

    // ---------- Reglas internas ----------

    private void ensurePending() {
        if (!isPending()) {
            throw new BusinessException("Solo se puede modificar una orden pendiente");
        }
    }

    private void changeStatus(short newStatusId) {
        this.orderStatusId = newStatusId;
        this.orderStatus = null; // la navegación se vuelve a resolver en persistencia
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

    // ---------- Reconstrucción (usado solo por el mapper de persistencia) ----------

    public void restoreState(Short orderStatusId, BigDecimal subtotal,
                             BigDecimal discountTotal, BigDecimal total) {
        this.orderStatusId = orderStatusId;
        this.subtotal = subtotal;
        this.discountTotal = discountTotal;
        this.total = total;
    }

    public void restoreItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }

    public void restoreDiscount(OrderDiscount discount) {
        discount.setOrder(this);
        discounts.add(discount);
    }

    // ---------- Getters y setters ----------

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

    public Short getOrderStatusId() {
        return orderStatusId;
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

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiscountTotal() {
        return discountTotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        this.customerId = customer != null ? customer.getId() : null;
    }

    public DiscountPeriod getDiscountPeriod() {
        return discountPeriod;
    }

    public void setDiscountPeriod(DiscountPeriod discountPeriod) {
        this.discountPeriod = discountPeriod;
        this.discountPeriodId = discountPeriod != null ? discountPeriod.getId() : null;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<OrderDiscount> getDiscounts() {
        return Collections.unmodifiableList(discounts);
    }

    public List<InventoryMovement> getInventoryMovements() {
        return inventoryMovements;
    }

    public void setInventoryMovements(List<InventoryMovement> inventoryMovements) {
        this.inventoryMovements = inventoryMovements;
    }
}
