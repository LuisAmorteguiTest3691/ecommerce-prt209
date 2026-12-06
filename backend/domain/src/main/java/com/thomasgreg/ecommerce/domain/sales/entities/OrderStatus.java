package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;

/**
 * Catálogo fijo SALES.OrderStatuses. Los ids son constantes conocidas por el código.
 */
public class OrderStatus extends EntityBase<Short> {

    public static final short PENDING = 1;
    public static final short PAID = 2;
    public static final short CANCELLED = 3;

    private String code;
    private String name;
    private boolean active = true;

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
}
