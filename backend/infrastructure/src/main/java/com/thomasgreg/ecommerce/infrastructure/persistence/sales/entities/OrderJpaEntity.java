package com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Orders", schema = "SALES",
        uniqueConstraints = @UniqueConstraint(name = "UQ_Orders_OrderNumber", columnNames = "OrderNumber"),
        indexes = @Index(name = "IX_Orders_CustomerId_OrderDate", columnList = "CustomerId, OrderDate"))
@Check(name = "CK_Orders_Totals", constraints = "Subtotal >= 0 AND DiscountTotal >= 0 AND Total >= 0")
public class OrderJpaEntity extends AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @Column(name = "OrderNumber", length = 20, nullable = false)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DiscountPeriodId",
            foreignKey = @ForeignKey(name = "FK_Orders_DiscountPeriods"))
    private DiscountPeriodJpaEntity discountPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_Orders_Customers"))
    private CustomerJpaEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "OrderStatusId", nullable = false, columnDefinition = "tinyint",
            foreignKey = @ForeignKey(name = "FK_Orders_OrderStatuses"))
    private OrderStatusJpaEntity orderStatus;

    @Column(name = "OrderDate", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "IsRandomOrder", nullable = false)
    private boolean randomOrder;

    @Column(name = "Subtotal", precision = 18, scale = 2, nullable = false)
    private BigDecimal subtotal;

    @Column(name = "DiscountTotal", precision = 18, scale = 2, nullable = false)
    private BigDecimal discountTotal;

    @Column(name = "Total", precision = 18, scale = 2, nullable = false)
    private BigDecimal total;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemJpaEntity> items = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDiscountJpaEntity> discounts = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public DiscountPeriodJpaEntity getDiscountPeriod() {
        return discountPeriod;
    }

    public void setDiscountPeriod(DiscountPeriodJpaEntity discountPeriod) {
        this.discountPeriod = discountPeriod;
    }

    public CustomerJpaEntity getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerJpaEntity customer) {
        this.customer = customer;
    }

    public OrderStatusJpaEntity getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatusJpaEntity orderStatus) {
        this.orderStatus = orderStatus;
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

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDiscountTotal() {
        return discountTotal;
    }

    public void setDiscountTotal(BigDecimal discountTotal) {
        this.discountTotal = discountTotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<OrderItemJpaEntity> getItems() {
        return items;
    }

    public void setItems(List<OrderItemJpaEntity> items) {
        this.items = items;
    }

    public List<OrderDiscountJpaEntity> getDiscounts() {
        return discounts;
    }

    public void setDiscounts(List<OrderDiscountJpaEntity> discounts) {
        this.discounts = discounts;
    }
}
