package com.thomasgreg.ecommerce.domain.promotions.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DiscountPeriod extends AuditableEntity<Integer> {

    private String name;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private boolean active = true;

    // ---------- Navegación ----------
    private List<Order> orders = new ArrayList<>();

    // ---------- Reglas ----------

    public void changeRange(LocalDateTime startAt, LocalDateTime endAt) {
        if (startAt == null || endAt == null) {
            throw new BusinessException("Las fechas del periodo son obligatorias");
        }
        if (!endAt.isAfter(startAt)) {
            throw new BusinessException("La fecha final debe ser posterior a la inicial");
        }
        this.startAt = startAt;
        this.endAt = endAt;
    }

    /**
     * Intervalo semiabierto [startAt, endAt): incluye el inicio y excluye el fin.
     */
    public boolean isInRange(LocalDateTime moment) {
        return active
                && !moment.isBefore(startAt)
                && moment.isBefore(endAt);
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    // ---------- Getters y setters ----------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public boolean isActive() {
        return active;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
