package com.thomasgreg.ecommerce.domain.promotions.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderDiscount;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DiscountType extends AuditableEntity<Short> {

    public static final String TIME_RANGE = "TIME_RANGE";
    public static final String RANDOM_ORDER = "RANDOM_ORDER";
    public static final String FREQUENT_CUSTOMER = "FREQUENT_CUSTOMER";

    private static final BigDecimal MAX_PERCENTAGE = new BigDecimal("100");

    private String code;
    private String name;
    private BigDecimal percentage;
    private boolean requiresActivePeriod;
    private boolean active = true;

    private List<OrderDiscount> orderDiscounts = new ArrayList<>();

    public void changePercentage(BigDecimal newPercentage) {
        if (newPercentage == null
                || newPercentage.compareTo(BigDecimal.ZERO) < 0
                || newPercentage.compareTo(MAX_PERCENTAGE) > 0) {
            throw new BusinessException("El porcentaje debe estar entre 0 y 100");
        }
        this.percentage = newPercentage;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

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

    public BigDecimal getPercentage() {
        return percentage;
    }

    public boolean isRequiresActivePeriod() {
        return requiresActivePeriod;
    }

    public void setRequiresActivePeriod(boolean requiresActivePeriod) {
        this.requiresActivePeriod = requiresActivePeriod;
    }

    public boolean isActive() {
        return active;
    }

    public List<OrderDiscount> getOrderDiscounts() {
        return orderDiscounts;
    }

    public void setOrderDiscounts(List<OrderDiscount> orderDiscounts) {
        this.orderDiscounts = orderDiscounts;
    }
}
