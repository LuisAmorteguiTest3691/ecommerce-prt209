package com.thomasgreg.ecommerce.domain.master.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;

import java.math.BigDecimal;

public class SystemParameter extends AuditableEntity<Integer> {

    public static final String FREQUENT_CUSTOMER_MIN_ORDERS = "FREQUENT_CUSTOMER_MIN_ORDERS";
    public static final String LOGIN_MAX_ATTEMPTS = "LOGIN_MAX_ATTEMPTS";
    public static final String LOGIN_LOCKOUT_MINUTES = "LOGIN_LOCKOUT_MINUTES";

    private String paramKey;
    private String paramValue;
    private String description;
    private boolean active = true;

    public void changeValue(String newValue) {
        if (newValue == null || newValue.isBlank()) {
            throw new BusinessException("El valor del parámetro no puede estar vacío");
        }
        this.paramValue = newValue.trim();
    }

    public int asInt() {
        try {
            return Integer.parseInt(paramValue);
        } catch (NumberFormatException e) {
            throw new BusinessException("El parámetro " + paramKey + " no es un número entero", e);
        }
    }

    public BigDecimal asDecimal() {
        try {
            return new BigDecimal(paramValue);
        } catch (NumberFormatException e) {
            throw new BusinessException("El parámetro " + paramKey + " no es un número decimal", e);
        }
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public String getParamKey() {
        return paramKey;
    }

    public void setParamKey(String paramKey) {
        this.paramKey = paramKey;
    }

    public String getParamValue() {
        return paramValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }
}