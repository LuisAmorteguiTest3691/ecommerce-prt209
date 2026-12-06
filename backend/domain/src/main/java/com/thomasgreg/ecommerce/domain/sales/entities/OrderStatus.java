package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;

import java.util.ArrayList;
import java.util.List;

public class OrderStatus extends EntityBase<Short> {

    public static final short PENDING = 1;
    public static final short PAID = 2;
    public static final short CANCELLED = 3;

    private String code;
    private String name;
    private boolean active = true;

    private List<Order> orders = new ArrayList<>();

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
